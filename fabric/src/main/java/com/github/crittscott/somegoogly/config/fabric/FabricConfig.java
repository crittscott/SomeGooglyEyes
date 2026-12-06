package com.github.crittscott.somegoogly.config.fabric;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.config.ClientConfig;
import com.github.crittscott.somegoogly.config.ConfigValue;
import com.github.crittscott.somegoogly.config.ServerConfig;
import com.github.crittscott.somegoogly.migration.fabric.FabricMigration;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fabric TOML storage for the shared {@link ClientConfig} and {@link ServerConfig} runtime values,
 * since Fabric has no config system, over NightConfig's TOML parser. The client file loads once at
 * client start. The active world's server file is created and loaded when the server starts and
 * again at the start of each {@code /reload}; its values return to defaults when the server stops.
 * A file missing any key, such as one from an earlier release, is completed with only the absent
 * keys at their defaults; existing values and comments are retained.
 */
public final class FabricConfig {

    /** The per-world directory Forge keeps server configs in, mirrored here. */
    private static final String SERVER_CONFIG_DIR = "serverconfig";

    private FabricConfig() {}

    private static boolean addMissing(CommentedConfig values, CommentedConfig defaults) {
        boolean changed = false;
        for (CommentedConfig.Entry entry : defaults.entrySet()) {
            List<String> key = List.of(entry.getKey());
            Object existing = values.get(key);
            Object fallback = entry.getValue();
            if (!values.contains(key)) {
                values.set(key, fallback);
                values.setComment(key, entry.getComment());
                changed = true;
            } else if (existing instanceof CommentedConfig table
                    && fallback instanceof CommentedConfig defaultTable) {
                changed |= addMissing(table, defaultTable);
            }
        }
        return changed;
    }

    /**
     * Apply {@code document}'s values to {@code settings}. Every table is resolved first, so a
     * malformed one leaves the shared runtime configuration untouched; a setting the document lacks
     * returns to its default.
     *
     * @param document the parsed config document
     * @param settings the settings to apply it to
     */
    public static void apply(UnmodifiableConfig document, List<ConfigValue<?>> settings) {
        for (ConfigValue<?> setting : settings) {
            section(document, setting.section());
        }
        settings.forEach(ConfigValue::reset);
        for (ConfigValue<?> setting : settings) {
            Map<String, Object> values = section(document, setting.section());
            String key = setting.key();
            if (setting instanceof ConfigValue.Flag flag) {
                flag.set(bool(values, key, flag.defaultValue()));
            } else if (setting instanceof ConfigValue.Ranged ranged) {
                assign(ranged, key, integer(values, key, ranged.defaultValue()));
            } else if (setting instanceof ConfigValue.Parsed<?> list) {
                assign(list, key, strings(values, key, list.defaultValue()));
            }
        }
    }

    /**
     * Assign {@code raw} to {@code target}, logging each entry its validator rejects.
     *
     * @param target the list setting to assign
     * @param key the setting's key, for the log messages
     * @param raw the entries read from the file
     */
    public static void assign(ConfigValue.Parsed<?> target, String key, List<String> raw) {
        target.set(raw);
        boolean anyValid = false;
        for (String entry : raw) {
            if (target.valid().test(entry)) {
                anyValid = true;
            } else {
                SomeGooglyCommon.LOGGER.warn(
                        "Config key '{}' has an invalid entry '{}'; ignoring it", key, entry);
            }
        }
        if (!raw.isEmpty() && !anyValid) {
            SomeGooglyCommon.LOGGER.warn(
                    "Config key '{}' has no valid entries; using the default {}",
                    key,
                    target.get());
        }
    }

    /**
     * Assign {@code raw} to {@code target}, logging when its range clamps the value.
     *
     * @param target the integer setting to assign
     * @param key the setting's key, for the log message
     * @param raw the value read from the file
     */
    public static void assign(ConfigValue<Integer> target, String key, int raw) {
        target.set(raw);
        if (target.get() != raw) {
            SomeGooglyCommon.LOGGER.warn(
                    "Config key '{}' value {} is out of range; using {}", key, raw, target.get());
        }
    }

    /**
     * The boolean at {@code key}, or {@code fallback} when absent or, logged, of another type.
     *
     * @param values the section's values
     * @param key the setting's key
     * @param fallback the value to use when the key is absent or not a boolean
     * @return the key's boolean, or {@code fallback}
     */
    public static boolean bool(Map<String, Object> values, String key, boolean fallback) {
        Object value = values.get(key);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        warnMismatch(key, "boolean", value, fallback);
        return fallback;
    }

    /**
     * Add only absent schema values, retaining existing values, unknown keys, and parsed comments.
     * The original text is retained in a sibling {@code .bak} file before completion reformats the
     * document.
     *
     * @param path the config file, backed up before rewriting
     * @param values the parsed document, completed in place
     * @param defaults the default file text supplying absent keys
     * @return whether any key was added and the file rewritten
     * @throws IOException when the defaults cannot be parsed or the file cannot be written
     */
    public static boolean completeIfMissing(Path path, CommentedConfig values, String defaults)
            throws IOException {
        if (!addMissing(values, parse(defaults))) {
            return false;
        }
        String completed = new TomlWriter().writeToString(values);
        Files.copy(
                path,
                path.resolveSibling(path.getFileName() + ".bak"),
                StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(path, completed, StandardCharsets.UTF_8);
        SomeGooglyCommon.LOGGER.info(
                "Added missing keys to config file {} (original retained in .bak)", path);
        return true;
    }

    /**
     * The integer at {@code key}, or {@code fallback} when absent or, logged, of another type.
     *
     * @param values the section's values
     * @param key the setting's key
     * @param fallback the value to use when the key is absent or not an integer
     * @return the key's integer, or {@code fallback}
     */
    public static int integer(Map<String, Object> values, String key, int fallback) {
        Object value = values.get(key);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Integer integer) {
            return integer;
        }
        if (value instanceof Long integer
                && integer >= Integer.MIN_VALUE
                && integer <= Integer.MAX_VALUE) {
            return integer.intValue();
        }
        warnMismatch(key, "integer", value, fallback);
        return fallback;
    }

    /**
     * Load the config file at {@code path} into {@code settings}, writing the defaults there if it
     * is absent and adding any keys it lacks. Returns whether it loaded; a failure is logged and
     * keeps the values already in effect.
     *
     * @param path the config file
     * @param settings the settings to load into
     * @return whether the file loaded
     */
    public static boolean load(Path path, List<ConfigValue<?>> settings) {
        try {
            String defaults = render(settings);
            CommentedConfig document = readOrCreate(path, defaults);
            apply(document, settings);
            completeIfMissing(path, document, defaults);
            return true;
        } catch (IOException | IllegalArgumentException failure) {
            SomeGooglyCommon.LOGGER.error(
                    "Could not load config {}; keeping the values already in effect",
                    path,
                    failure);
            return false;
        }
    }

    /**
     * Read {@code config/somegoogly-client.toml}, writing it with defaults if absent, into {@code
     * ClientConfig}.
     */
    public static void loadClient() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(ClientConfig.FILE_NAME);
        if (load(path, ClientConfig.settings())) {
            ClientConfig.onApplied();
        }
    }

    private static void loadServer(MinecraftServer server) {
        Path path =
                server.getWorldPath(LevelResource.ROOT)
                        .resolve(SERVER_CONFIG_DIR)
                        .resolve(ServerConfig.FILE_NAME);
        if (load(path, ServerConfig.settings())) {
            ServerConfig.onApplied();
        }
    }

    private static CommentedConfig parse(String source) throws IOException {
        CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new);
        try {
            new TomlParser().parse(new StringReader(source), config, ParsingMode.REPLACE);
        } catch (ParsingException e) {
            throw new IOException("Invalid TOML: " + e.getMessage(), e);
        }
        return config;
    }

    /**
     * Parse a whole file before applying any runtime values; a parse failure leaves its text
     * untouched.
     *
     * @param path the config file
     * @param defaults the default file text, written when the file is absent
     * @return the parsed document
     * @throws IOException when the file cannot be read or written, or is not valid TOML
     */
    public static CommentedConfig readOrCreate(Path path, String defaults) throws IOException {
        Files.createDirectories(path.getParent());
        if (Files.notExists(path)) {
            Files.writeString(path, defaults, StandardCharsets.UTF_8);
            SomeGooglyCommon.LOGGER.info("Wrote default config file {}", path);
        }
        String source = Files.readString(path, StandardCharsets.UTF_8);
        String migrated = FabricMigration.quoteReleasedHeader(source);
        CommentedConfig values = parse(migrated);
        if (!migrated.equals(source)) {
            FabricMigration.replaceFile(path, migrated);
        }
        return values;
    }

    /**
     * Load the server config at server start and each {@code /reload}, and reset it at server stop.
     */
    public static void registerServer() {
        ServerLifecycleEvents.SERVER_STARTING.register(FabricConfig::loadServer);
        // Before the reload's eye-config broadcast, so clients receive the re-read master switch.
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register(
                (server, resources) -> loadServer(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerConfig.resetDefaults());
    }

    /**
     * Render {@code settings} at their defaults as a commented file, section by section.
     *
     * @param settings the settings to render
     * @return the default config file's TOML text
     */
    public static String render(List<ConfigValue<?>> settings) {
        CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new);
        for (ConfigValue<?> setting : settings) {
            List<String> path = List.of(setting.section(), setting.key());
            config.set(path, setting.defaultValue());
            config.setComment(path, " " + setting.comment().replace("\n", "\n "));
        }
        return new TomlWriter().writeToString(config);
    }

    /**
     * Values from exactly the schema's declared table; similarly named keys elsewhere do not apply.
     *
     * @param values the parsed config document
     * @param section the schema table name
     * @return that table's values, or an empty map when the table is absent
     * @throws IllegalArgumentException when {@code section} is present but not a table
     */
    // Retain valueMap() for the pinned NightConfig dependency.
    @SuppressWarnings("deprecation")
    public static Map<String, Object> section(UnmodifiableConfig values, String section) {
        Object table = values.get(List.of(section));
        if (table == null) {
            return Map.of();
        }
        if (!(table instanceof UnmodifiableConfig config)) {
            throw new IllegalArgumentException("Config section is not a table: " + section);
        }
        return config.valueMap();
    }

    /**
     * The string array at {@code key}, or {@code fallback} when absent or, logged, not an array.
     * Non-string entries are logged and dropped.
     *
     * @param values the section's values
     * @param key the setting's key
     * @param fallback the value to use when the key is absent or not an array
     * @return the key's string entries, or {@code fallback}
     */
    public static List<String> strings(
            Map<String, Object> values, String key, List<String> fallback) {
        Object value = values.get(key);
        if (value == null) {
            return fallback;
        }
        if (!(value instanceof List<?> list)) {
            warnMismatch(key, "string array", value, fallback);
            return fallback;
        }
        List<String> strings = new ArrayList<>();
        for (Object entry : list) {
            if (entry instanceof String string) {
                strings.add(string);
            } else {
                SomeGooglyCommon.LOGGER.warn(
                        "Config key '{}' has a non-string array entry {} ({}); ignoring it",
                        key,
                        entry,
                        entry == null ? "null" : entry.getClass().getSimpleName());
            }
        }
        return strings;
    }

    private static void warnMismatch(String key, String expected, Object value, Object fallback) {
        SomeGooglyCommon.LOGGER.warn(
                "Config key '{}' expected a {} but found {} ({}); using default {}",
                key,
                expected,
                value,
                value.getClass().getSimpleName(),
                fallback);
    }
}

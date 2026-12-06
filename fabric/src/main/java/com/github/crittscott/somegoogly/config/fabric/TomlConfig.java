package com.github.crittscott.somegoogly.config.fabric;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.config.ConfigValue;
import com.github.crittscott.somegoogly.migration.fabric.FabricMigration;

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

/** Fabric configuration lifecycle and schema conversions over NightConfig's TOML parser. */
public final class TomlConfig {

    private TomlConfig() {}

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
     * @param document the parsed document
     * @param settings the settings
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
     * Assign {@code raw} to {@code target}, logging when its range clamps the value.
     *
     * @param target the target
     * @param key the key
     * @param raw the raw value
     */
    public static void assign(ConfigValue<Integer> target, String key, int raw) {
        target.set(raw);
        if (target.get() != raw) {
            SomeGooglyCommon.LOGGER.warn(
                    "Config key '{}' value {} is out of range; using {}", key, raw, target.get());
        }
    }

    /**
     * Assign {@code raw} to {@code target}, logging each entry its validator rejects.
     *
     * @param target the target
     * @param key the key
     * @param raw the raw value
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
     * The boolean at {@code key}, or {@code fallback} when absent or, logged, of another type.
     *
     * @param values the parsed values
     * @param key the key
     * @param fallback the value to use when the key is absent
     * @return the boolean value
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
     * @param path the file path
     * @param values the parsed values
     * @param defaults the default file text
     * @return {@code true} if missing values were added and the file rewritten
     * @throws java.io.IOException if an I/O error occurs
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
     * @param values the parsed values
     * @param key the key
     * @param fallback the value to use when the key is absent
     * @return the integer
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
     * Load {@code settings} from the TOML file at {@code path}, writing the defaults there if it is
     * absent and adding any keys it lacks. Returns whether it loaded; a failure is logged and
     * leaves the values in effect.
     *
     * @param path the file path
     * @param settings the settings
     * @return {@code true} if the config loaded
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
     * @param path the file path
     * @param defaults the default file text
     * @return the parsed document
     * @throws java.io.IOException if an I/O error occurs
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
     * Render {@code settings} at their defaults as a commented file, section by section.
     *
     * @param settings the settings
     * @return the file text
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
     * @param values the parsed values
     * @param section the section name
     * @return the values in the section
     */
    // The night-config on this checkout's Fabric classpath deprecates valueMap, but it still
    // returns the table's key-value view, which callers only read.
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
     * @param values the parsed values
     * @param key the key
     * @param fallback the value to use when the key is absent
     * @return the strings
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

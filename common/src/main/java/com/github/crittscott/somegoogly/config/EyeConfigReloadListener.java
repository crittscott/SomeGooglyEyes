package com.github.crittscott.somegoogly.config;

import static com.github.crittscott.somegoogly.config.EyeConfigModel.AGE_ADULT;
import static com.github.crittscott.somegoogly.config.EyeConfigModel.AGE_ANY;
import static com.github.crittscott.somegoogly.config.EyeConfigModel.AGE_BABY;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.config.EyeConfigModel.ConfigFile;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfigSet;
import com.github.crittscott.somegoogly.config.EyeConfigModel.Variant;
import com.github.crittscott.somegoogly.config.EyeConfigModel.VersionedEntry;
import com.github.crittscott.somegoogly.network.EyeConfigSyncPacket;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import javax.annotation.Nullable;

/**
 * Loads eye geometry configs from datapacks: scans {@code data/<namespace>/eyes/*.json}, one file
 * per entity (the file path is the entity id). Each file contains versioned/age-selected entries;
 * reload selects the entries that match the currently loaded mod version for that namespace. When
 * no entry matches, the nearest generation is used instead ({@link
 * VersionRangeMatcher#nearestVersion}) and the mismatch is logged — eyes are cosmetic, so degraded
 * placement beats silently dropping the file (which would also permanently store a no-eyes roll for
 * mobs spawned during the window).
 */
public class EyeConfigReloadListener extends SimpleJsonResourceReloadListener {

    /** The listener's identity for loaders that key reload listeners by id. */
    public static final ResourceLocation ID = SomeGooglyCommon.id("eye_configs");

    /**
     * The data-pack directory eye definitions live in: {@code data/<namespace>/eyes/<path>.json}.
     */
    private static final String EYE_DIRECTORY = "eyes";

    /** Maps eye-definition files to and from entity type ids. */
    public static final FileToIdConverter EYE_FILES = FileToIdConverter.json(EYE_DIRECTORY);

    private static final Gson GSON = new Gson();

    /**
     * Files arrive as raw JSON and are decoded here rather than by the base class, so each file's
     * parse failure is reported and counted in the reload summary.
     */
    public EyeConfigReloadListener() {
        super(GSON, EYE_DIRECTORY);
    }

    /**
     * Construct the file path for {@code typeId}'s eye definition. Does not check filesystem
     * containment; callers accepting a client-authored identifier must first require membership in
     * the entity registry.
     *
     * @param packRoot the datapack's root directory
     * @param typeId the entity type id
     * @return the path of the entity type's eye file within the pack
     */
    public static Path eyeFile(Path packRoot, ResourceLocation typeId) {
        ResourceLocation file = EYE_FILES.idToFile(typeId);
        return packRoot.resolve(PackType.SERVER_DATA.getDirectory())
                .resolve(file.getNamespace())
                .resolve(file.getPath());
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> files,
            @Nullable ResourceManager resourceManager,
            @Nullable ProfilerFiller profiler) {
        Map<ResourceLocation, RuntimeConfigSet> selected = new HashMap<>();
        int skippedModNotInstalled = 0;
        int failedParse = 0;
        int rejected = 0;
        Map<Fallback, Integer> fallbacks = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            // Hard exclusion, not config: no config for the dragon may ever load, from any
            // datapack.
            if (ServerEyeConfigs.isExcluded(entry.getKey())) {
                SomeGooglyCommon.LOGGER.warn(
                        "Ignoring eye config {}; the ender dragon is hard-excluded from googly eyes",
                        entry.getKey());
                continue;
            }
            // A bundled definition for an absent optional mod is the common case, not an error:
            // skip it quietly and account for it in the summary so the loaded/total gap doesn't
            // read as data loss.
            Optional<String> loadedVersion =
                    ModVersionLookup.versionForNamespace(entry.getKey().getNamespace());
            if (loadedVersion.isEmpty()) {
                skippedModNotInstalled++;
                continue;
            }
            // Every field is required, so a typo'd datapack fails to parse rather than quietly
            // decoding to defaults. Any decode error rejects the whole file: a partial result would
            // silently drop the bad entry, eye, or variant and load the rest.
            DataResult<ConfigFile> parsed =
                    ConfigFile.CODEC.parse(JsonOps.INSTANCE, entry.getValue());
            ConfigFile file = parsed.result().orElse(null);
            if (file == null) {
                SomeGooglyCommon.LOGGER.error(
                        "Ignoring invalid eye config {}: {}",
                        entry.getKey(),
                        parsed.error().orElseThrow().message());
                failedParse++;
                continue;
            }
            RuntimeConfigSet config =
                    selectForLoadedVersion(entry.getKey(), file, loadedVersion.get(), fallbacks);
            if (!config.hasAnyConfig()) {
                SomeGooglyCommon.LOGGER.warn(
                        "Ignoring eye config {}: no usable entry", entry.getKey());
                rejected++;
                continue;
            }
            EyeConfigLimits.Issue error =
                    EyeConfigLimits.validateSync(Map.of(entry.getKey(), config));
            if (error == null) {
                selected.put(entry.getKey(), config);
            } else {
                rejected++;
                SomeGooglyCommon.LOGGER.error(
                        "Ignoring unsafe eye config {}: {}", entry.getKey(), error.diagnostic());
            }
        }
        int fallbackTotal = 0;
        for (Map.Entry<Fallback, Integer> fallback : fallbacks.entrySet()) {
            Fallback key = fallback.getKey();
            fallbackTotal += fallback.getValue();
            SomeGooglyCommon.LOGGER.info(
                    "{} eye configs for '{}' have no entry for installed version {}; using entry version {}."
                            + " Placement may be off.",
                    fallback.getValue(),
                    key.namespace(),
                    key.installed(),
                    key.used());
        }
        EyeConfigSyncPacket packet = ServerEyeConfigs.packetFor(selected);
        EyeConfigLimits.Issue refusal = packet.refusal();
        if (refusal != null) {
            SomeGooglyCommon.LOGGER.error(
                    "Eye config reload exceeds the limits clients accept; keeping the previous configs: {}",
                    refusal.diagnostic());
            return;
        }
        boolean changed = ServerEyeConfigs.replaceIfChanged(packet);
        SomeGooglyCommon.LOGGER.info(
                "Eye config reload {}: {} selected eye configs from {} files ({} skipped: mod not installed,"
                        + " {} failed to parse, {} rejected: no usable entry or unsafe; {} using another version's entry)",
                changed ? "applied" : "unchanged",
                selected.size(),
                files.size(),
                skippedModNotInstalled,
                failedParse,
                rejected,
                fallbackTotal);
        if (selected.isEmpty()) {
            SomeGooglyCommon.LOGGER.warn(
                    "No eye configs are loaded, so no entity can have googly eyes");
        }
    }

    private static RuntimeConfig choose(
            ResourceLocation entityId,
            String age,
            @Nullable RuntimeConfig existing,
            RuntimeConfig next) {
        if (existing != null) {
            SomeGooglyCommon.LOGGER.warn(
                    "Multiple SomeGoogly entries match {} age {}; keeping the first",
                    entityId,
                    age);
            return existing;
        }
        return next;
    }

    /**
     * One namespace's version fallback during a reload; reloads count files per fallback and log
     * each once.
     */
    private record Fallback(String namespace, String installed, String used) {}

    private static RuntimeConfigSet selectForLoadedVersion(
            ResourceLocation entityId,
            ConfigFile file,
            String loaded,
            Map<Fallback, Integer> fallbacks) {
        List<VersionedEntry> validEntries = new ArrayList<>();
        for (VersionedEntry entry : file.entries) {
            if (VersionRangeMatcher.isValid(entry.version)) {
                validEntries.add(entry);
            } else {
                SomeGooglyCommon.LOGGER.warn(
                        "Invalid eye config {} version range '{}'; entry will not match",
                        entityId,
                        entry.version);
            }
        }

        RuntimeConfigSet set =
                select(
                        entityId,
                        validEntries,
                        entry -> VersionRangeMatcher.matches(entry.version, loaded));
        if (set.hasAnyConfig()) {
            return set;
        }

        // No entry declares itself valid for the installed version. A misplaced eye can't crash
        // anything (unresolved attach tokens simply don't attach), so fall back to the nearest
        // generation instead of dropping the file — and record it for the reload's log.
        List<String> declared = new ArrayList<>();
        for (VersionedEntry entry : validEntries) {
            declared.add(entry.version);
        }
        String nearest = VersionRangeMatcher.nearestVersion(declared, loaded);
        if (nearest == null) {
            return set; // nothing usable declared anywhere; nothing to fall back to
        }
        fallbacks.merge(new Fallback(entityId.getNamespace(), loaded, nearest), 1, Integer::sum);
        // Same-version entries fall back as one generation, so adult/baby pairs stay together.
        return select(entityId, validEntries, entry -> nearest.equals(entry.version));
    }

    /**
     * Run the age bucketing (adult/baby/any, first entry per bucket wins) over the accepted
     * entries. The picker export also runs it over the file it is about to write, so it checks the
     * definitions a reload would install.
     *
     * @param entityId the entity type the entries belong to, for log messages
     * @param entries the accepted entries, in file order
     * @param versionFilter accepts the entries that apply to the loaded version
     * @return the selected config for each age
     */
    public static RuntimeConfigSet select(
            ResourceLocation entityId,
            List<VersionedEntry> entries,
            Predicate<VersionedEntry> versionFilter) {
        RuntimeConfigSet set = new RuntimeConfigSet();
        for (VersionedEntry entry : entries) {
            if (!versionFilter.test(entry)) {
                continue;
            }

            String age = entry.age.trim().toLowerCase(Locale.ROOT);
            RuntimeConfig runtime = toRuntime(entry);
            switch (age) {
                case AGE_ADULT -> set.adult = choose(entityId, AGE_ADULT, set.adult, runtime);
                case AGE_BABY -> set.baby = choose(entityId, AGE_BABY, set.baby, runtime);
                case AGE_ANY -> set.any = choose(entityId, AGE_ANY, set.any, runtime);
                default ->
                        SomeGooglyCommon.LOGGER.warn(
                                "Ignoring eye config {} with invalid age '{}'",
                                entityId,
                                entry.age);
            }
        }
        return set;
    }

    private static RuntimeConfig toRuntime(VersionedEntry entry) {
        RuntimeConfig runtime = new RuntimeConfig();
        runtime.enabled = entry.enabled;
        runtime.variants = usableVariants(entry);
        return runtime;
    }

    /**
     * Filter an entry's {@code variants} down to the usable ones (those with at least one head). A
     * config left with none is not {@link RuntimeConfig#isUsable}.
     */
    private static List<Variant> usableVariants(VersionedEntry entry) {
        List<Variant> result = new ArrayList<>();
        for (Variant v : entry.variants) {
            if (!v.heads.isEmpty()) {
                result.add(v);
            }
        }
        return result;
    }
}

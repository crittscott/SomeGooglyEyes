package com.github.crittscott.somegoogly.config;

import com.github.crittscott.somegoogly.eye.EyeDefinition;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Contract;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

/**
 * The complete eye-definition data model shared by datapack loading, runtime selection, network
 * synchronization, and picker export. All serialized shapes live together here; resolved rendering
 * views and side-specific storage live elsewhere.
 *
 * <p>Every codec field is required on serialized input; the Java initializers are construction
 * defaults, not decoding defaults. Instances and their lists are mutable while a loader or picker
 * assembles them, but a validated config graph is treated as read-only after installation in a
 * side-specific store.
 */
public final class EyeConfigModel {

    /** The age name for adult-only configs. */
    public static final String AGE_ADULT = "adult";

    /** The age name for baby-only configs. */
    public static final String AGE_BABY = "baby";

    /** The age name for age-independent configs. */
    public static final String AGE_ANY = "any";
    private static final String ATTACHMENT_INDEX_PREFIX = "#";
    private static final String ATTACHMENT_SEPARATOR = "/";

    /**
     * The attachment tokens the renderers name a model's body, head, and root by, and eye files
     * use.
     */
    public static final String PART_BODY = "body";

    /** The attachment token for a model's head. */
    public static final String PART_HEAD = "head";

    /** The attachment token for a model's root. */
    public static final String PART_ROOT = "root";

    private EyeConfigModel() {}

    /**
     * A positional name for a model part with no stable named segment.
     *
     * @param index the part's position among its siblings
     * @return the positional segment
     */
    public static String attachmentIndex(int index) {
        return ATTACHMENT_INDEX_PREFIX + index;
    }

    /**
     * Join raw model-part segments in their root-to-leaf order.
     *
     * @param segments the raw segments, root first
     * @return the joined path
     */
    public static String attachmentPath(Iterable<String> segments) {
        return String.join(ATTACHMENT_SEPARATOR, segments);
    }

    /**
     * Append a raw model-part name, preserving an empty root prefix.
     *
     * @param prefix the parent's path, or empty for a root
     * @param name the part's raw name
     * @return the part's path
     */
    public static String attachmentPath(String prefix, String name) {
        return prefix.isEmpty() ? name : prefix + ATTACHMENT_SEPARATOR + name;
    }

    /**
     * Split an authored path before resolver-specific normalization.
     *
     * @param token the attachment path
     * @return the path's raw segments
     */
    public static String[] attachmentSegments(String token) {
        return token.split(ATTACHMENT_SEPARATOR);
    }

    /**
     * Resolve a stable 0..1 roll through a runtime config's cumulative variant weights.
     *
     * @param config the runtime config, or {@code null}
     * @param roll the stable roll in 0..1
     * @return the chosen variant's index, or 0 if there is none
     */
    public static int chooseVariantIndex(@Nullable RuntimeConfig config, float roll) {
        return chooseVariantIndex(config, roll, variant -> true);
    }

    /**
     * Resolve a stable 0..1 roll through the cumulative weights of the runtime config's {@code
     * eligible} variants alone; 0 when none has weight.
     *
     * @param config the runtime config, or {@code null}
     * @param roll the stable roll in 0..1
     * @param eligible accepts the variants that may be chosen
     * @return the chosen variant's index
     */
    public static int chooseVariantIndex(
            @Nullable RuntimeConfig config, float roll, Predicate<Variant> eligible) {
        if (config == null || config.variants.isEmpty()) {
            return 0;
        }
        double total = 0;
        int last = 0;
        for (int i = 0; i < config.variants.size(); i++) {
            Variant variant = config.variants.get(i);
            if (eligible.test(variant)) {
                total += variant.weight;
                last = i;
            }
        }
        if (total <= 0) {
            return 0;
        }
        double target = roll * total;
        double accumulated = 0;
        for (int i = 0; i < config.variants.size(); i++) {
            Variant variant = config.variants.get(i);
            if (eligible.test(variant)) {
                accumulated += variant.weight;
                if (target < accumulated) {
                    return i;
                }
            }
        }
        return last;
    }

    /**
     * The partial layout's variant for a stable 0..1 roll: {@link #chooseVariantIndex} among the
     * variants that place eyes on a head {@code shown} accepts, so a variant with eyes only on
     * parts the presentation lacks never leaves it blank.
     *
     * @param config the runtime config, or {@code null}
     * @param roll the stable roll in 0..1
     * @param shown accepts the heads the partial layout presents
     * @return the chosen variant's index
     */
    public static int chooseVariantShowing(
            @Nullable RuntimeConfig config, float roll, Predicate<HeadConfig> shown) {
        return chooseVariantIndex(config, roll, variant -> shows(variant, shown));
    }

    /**
     * Whether a partial layout (a placed head, a boat hull) of {@code config} has eyes to show:
     * {@code config} is usable and has a weighted variant with a head {@code shown} accepts.
     *
     * @param config the runtime config, or {@code null}
     * @param shown accepts the heads the partial layout presents
     * @return whether some weighted variant has a shown head
     */
    @Contract("null, _ -> false")
    public static boolean hasVariantShowing(
            @Nullable RuntimeConfig config, Predicate<HeadConfig> shown) {
        return RuntimeConfig.isUsable(config)
                && config.variants.stream().anyMatch(variant -> shows(variant, shown));
    }

    /**
     * The raw final segment of an authored attachment path.
     *
     * @param token the attachment path
     * @return the text after the last separator, or the whole token if it has none
     */
    public static String lastAttachmentSegment(String token) {
        return token.substring(
                token.lastIndexOf(ATTACHMENT_SEPARATOR) + ATTACHMENT_SEPARATOR.length());
    }

    private static boolean shows(Variant variant, Predicate<HeadConfig> shown) {
        return variant.weight > 0 && variant.heads.stream().anyMatch(shown);
    }

    /** Raw datapack file structure (one file per entity). */
    public static class ConfigFile {
        /** Codec for one datapack file. */
        public static final Codec<ConfigFile> CODEC =
                RecordCodecBuilder.create(inst ->
                        inst.group(
                                        VersionedEntry.CODEC
                                                .listOf()
                                                .fieldOf("entries")
                                                .forGetter(file -> file.entries))
                                .apply(
                                        inst,
                                        entries -> {
                                            ConfigFile file = new ConfigFile();
                                            file.entries = entries;
                                            return file;
                                        }));

        private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

        /**
         * Required ordered entries; version selection keeps the first match for each age bucket.
         */
        public List<VersionedEntry> entries = List.of();

        private static void addAge(
                List<VersionedEntry> entries,
                String age,
                @Nullable RuntimeConfig base,
                Map<String, RuntimeConfig> authored,
                String versionRange,
                UnaryOperator<String> canon) {
            boolean replaced = authored.containsKey(age);
            RuntimeConfig config = replaced ? authored.get(age) : base;
            RuntimeConfig pruned =
                    RuntimeConfig.pruned(config, replaced ? UnaryOperator.identity() : canon);
            if (pruned == null && config != null && !config.enabled) {
                pruned = new RuntimeConfig();
                pruned.enabled = false;
            }
            if (pruned != null) {
                entries.add(VersionedEntry.of(versionRange, age, pruned));
            }
        }

        /**
         * The version declaration an export writes for {@code namespace}, from its loaded version:
         * the exact game version for Minecraft, the current minor-release range ({@link
         * VersionRangeMatcher#rangeFor}) for any other mod. Empty when nothing owns the namespace.
         *
         * @param namespace the namespace being exported
         * @return the version declaration, or empty if no loaded mod owns the namespace
         */
        public static Optional<String> exportVersion(String namespace) {
            return ModVersionLookup.versionForNamespace(namespace)
                    .map(version ->
                            ResourceLocation.DEFAULT_NAMESPACE.equals(namespace)
                                    ? version
                                    : VersionRangeMatcher.rangeFor(version));
        }

        /**
         * Overlay authored age buckets on a resolved set without mutating it. Untouched buckets,
         * including disabled ones, survive; authored tokens are already canonical. Returns null
         * when no entry remains after pruning.
         *
         * @param base the resolved set to overlay, or {@code null} for none
         * @param authored the authored configs, by age name
         * @param versionRange the version selector written on every entry
         * @param canon maps a base head's attach token to its canonical form
         * @return the overlaid file, or {@code null} if no entry remains
         */
        @Nullable
        public static ConfigFile overlay(
                @Nullable RuntimeConfigSet base,
                Map<String, RuntimeConfig> authored,
                String versionRange,
                UnaryOperator<String> canon) {
            List<VersionedEntry> entries = new ArrayList<>();
            addAge(
                    entries,
                    AGE_ADULT,
                    base == null ? null : base.adult,
                    authored,
                    versionRange,
                    canon);
            addAge(
                    entries,
                    AGE_BABY,
                    base == null ? null : base.baby,
                    authored,
                    versionRange,
                    canon);
            addAge(entries, AGE_ANY, base == null ? null : base.any, authored, versionRange, canon);
            if (entries.isEmpty()) {
                return null;
            }
            ConfigFile file = new ConfigFile();
            file.entries = entries;
            return file;
        }

        /**
         * Write this file to {@code path} as pretty-printed datapack JSON, creating parent
         * directories.
         *
         * @param path the file to write
         * @throws IOException when the directories or file cannot be written
         */
        public void writeJson(Path path) throws IOException {
            JsonElement json =
                    CODEC.encodeStart(JsonOps.INSTANCE, this).getOrThrow(false, error -> {});
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(json) + "\n");
        }
    }

    /** One head attachment and the eyes placed on it. */
    public static class HeadConfig {
        /** Codec for one head attachment and its eyes. */
        public static final Codec<HeadConfig> CODEC =
                RecordCodecBuilder.create(inst ->
                        inst.group(
                                        Codec.STRING
                                                .fieldOf("attachPoint")
                                                .forGetter(head -> head.attachPoint),
                                        EyeDefinition.CODEC
                                                .listOf()
                                                .fieldOf("eyes")
                                                .forGetter(head -> head.eyes))
                                .apply(
                                        inst,
                                        (attachPoint, eyes) -> {
                                            HeadConfig head = new HeadConfig(attachPoint);
                                            head.eyes = eyes;
                                            return head;
                                        }));

        /** Nonblank attachment token, canonicalized when produced by the picker. */
        public String attachPoint;

        /** Required eye list; installed heads contain at least one eye. */
        public List<EyeDefinition> eyes = List.of();

        /**
         * A head on the given attachment with no eyes yet.
         *
         * @param attachPoint the attachment token
         */
        public HeadConfig(String attachPoint) {
            this.attachPoint = attachPoint;
        }
    }

    /** Runtime structure selected by version and age, then synchronized to clients. */
    public static class RuntimeConfig {
        /** Codec for one selected age config. */
        public static final Codec<RuntimeConfig> CODEC =
                RecordCodecBuilder.create(inst ->
                        inst.group(
                                        Codec.BOOL
                                                .fieldOf("enabled")
                                                .forGetter(config -> config.enabled),
                                        Variant.CODEC
                                                .listOf()
                                                .fieldOf("variants")
                                                .forGetter(config -> config.variants))
                                .apply(
                                        inst,
                                        (enabled, variants) -> {
                                            RuntimeConfig config = new RuntimeConfig();
                                            config.enabled = enabled;
                                            config.variants = variants;
                                            return config;
                                        }));

        /** Whether this selected age config may be used for rendering and application. */
        public boolean enabled = true;

        /**
         * Required variants; an enabled installed config has at least one with positive total
         * weight.
         */
        public List<Variant> variants = List.of();

        /**
         * Whether a config is present, enabled, and has at least one variant.
         *
         * @param config the config to check, or {@code null}
         * @return whether the config can be used
         */
        @Contract("null -> false")
        public static boolean isUsable(@Nullable RuntimeConfig config) {
            return config != null && config.enabled && !config.variants.isEmpty();
        }

        /**
         * Drop heads with no eyes and variants with no heads, canonicalizing each surviving head's
         * attach token through {@code canon}. Returns {@code null} when {@code config} is {@code
         * null} or nothing survives pruning.
         *
         * @param config the config to prune, or {@code null}
         * @param canon maps each surviving head's attach token to its canonical form
         * @return the pruned copy, or {@code null} if nothing survives
         */
        @Nullable
        public static RuntimeConfig pruned(
                @Nullable RuntimeConfig config, UnaryOperator<String> canon) {
            if (config == null) {
                return null;
            }
            List<Variant> variants = new ArrayList<>();
            for (Variant sourceVariant : config.variants) {
                List<HeadConfig> heads = new ArrayList<>();
                for (HeadConfig sourceHead : sourceVariant.heads) {
                    if (sourceHead.eyes.isEmpty()) {
                        continue;
                    }
                    HeadConfig head = new HeadConfig(canon.apply(sourceHead.attachPoint));
                    head.eyes = sourceHead.eyes;
                    heads.add(head);
                }
                if (heads.isEmpty()) {
                    continue;
                }
                Variant variant = new Variant();
                variant.weight = sourceVariant.weight;
                variant.heads = heads;
                variants.add(variant);
            }
            if (variants.isEmpty()) {
                return null;
            }
            RuntimeConfig pruned = new RuntimeConfig();
            pruned.enabled = config.enabled;
            pruned.variants = variants;
            return pruned;
        }
    }

    /** The adult, baby, and age-independent runtime configs for one entity type. */
    public static class RuntimeConfigSet {
        /** Codec for the synchronized per-entity config set; each age slot is optional. */
        public static final Codec<RuntimeConfigSet> CODEC =
                RecordCodecBuilder.create(inst ->
                        inst.group(
                                        RuntimeConfig.CODEC
                                                .optionalFieldOf(AGE_ADULT)
                                                .forGetter(set -> Optional.ofNullable(set.adult)),
                                        RuntimeConfig.CODEC
                                                .optionalFieldOf(AGE_BABY)
                                                .forGetter(set -> Optional.ofNullable(set.baby)),
                                        RuntimeConfig.CODEC
                                                .optionalFieldOf(AGE_ANY)
                                                .forGetter(set -> Optional.ofNullable(set.any)))
                                .apply(
                                        inst,
                                        (adult, baby, any) -> {
                                            RuntimeConfigSet set = new RuntimeConfigSet();
                                            set.adult = adult.orElse(null);
                                            set.baby = baby.orElse(null);
                                            set.any = any.orElse(null);
                                            return set;
                                        }));

        /** Adult-specific config, or {@code null} when this set does not define one. */
        @Nullable public RuntimeConfig adult;

        /** Age-independent fallback, or {@code null} when this set does not define one. */
        @Nullable public RuntimeConfig any;

        /** Baby-specific config, or {@code null} when this set does not define one. */
        @Nullable public RuntimeConfig baby;

        /**
         * The runtime config for this age, falling back to the age-independent {@code any} config
         * when the requested age has none of its own; {@code null} when neither exists.
         *
         * @param isBaby whether to select the baby config rather than the adult one
         * @return the config for that age, or {@code null}
         */
        @Nullable
        public RuntimeConfig get(boolean isBaby) {
            RuntimeConfig ageConfig = isBaby ? baby : adult;
            return ageConfig != null ? ageConfig : any;
        }

        /**
         * Whether any of the three age slots is populated.
         *
         * @return whether the set defines at least one age config
         */
        public boolean hasAnyConfig() {
            return adult != null || baby != null || any != null;
        }
    }

    /** One weighted placement arrangement. */
    public static class Variant {
        /** Codec for one weighted variant. */
        public static final Codec<Variant> CODEC =
                RecordCodecBuilder.create(inst ->
                        inst.group(
                                        Codec.DOUBLE
                                                .fieldOf("weight")
                                                .forGetter(variant -> variant.weight),
                                        HeadConfig.CODEC
                                                .listOf()
                                                .fieldOf("heads")
                                                .forGetter(variant -> variant.heads))
                                .apply(
                                        inst,
                                        (weight, heads) -> {
                                            Variant variant = new Variant();
                                            variant.weight = weight;
                                            variant.heads = heads;
                                            return variant;
                                        }));

        /** Required attachment groups; an installed variant contains at least one nonempty head. */
        public List<HeadConfig> heads = List.of();

        /**
         * Authored relative selection weight; validated installed values are finite and
         * nonnegative.
         */
        public double weight = 1.0;
    }

    /** One version- and age-selectable entry in a datapack file. */
    public static class VersionedEntry {
        /** Codec for one datapack entry. */
        public static final Codec<VersionedEntry> CODEC =
                RecordCodecBuilder.create(inst ->
                        inst.group(
                                        Codec.STRING
                                                .fieldOf("version")
                                                .forGetter(entry -> entry.version),
                                        Codec.STRING.fieldOf("age").forGetter(entry -> entry.age),
                                        Codec.BOOL
                                                .fieldOf("enabled")
                                                .forGetter(entry -> entry.enabled),
                                        Variant.CODEC
                                                .listOf()
                                                .fieldOf("variants")
                                                .forGetter(entry -> entry.variants))
                                .apply(
                                        inst,
                                        (version, age, enabled, variants) -> {
                                            VersionedEntry entry = new VersionedEntry();
                                            entry.version = version;
                                            entry.age = age;
                                            entry.enabled = enabled;
                                            entry.variants = variants;
                                            return entry;
                                        }));

        /** Authored age selector; reload accepts {@code adult}, {@code baby}, or {@code any}. */
        public String age = AGE_ANY;

        /** Whether the selected runtime config is enabled. */
        public boolean enabled = true;

        /** Required authored placement variants. */
        public List<Variant> variants = List.of();

        /**
         * Required version or version-range selector interpreted by {@link VersionRangeMatcher}.
         */
        public String version = "";

        /**
         * An entry carrying {@code config}'s enabled flag and variants under the given version and
         * age.
         *
         * @param versionRange the entry's version or version-range selector
         * @param age the entry's age selector
         * @param config the runtime config whose enabled flag and variants the entry carries
         * @return the new entry
         */
        public static VersionedEntry of(String versionRange, String age, RuntimeConfig config) {
            VersionedEntry entry = new VersionedEntry();
            entry.version = versionRange;
            entry.age = age;
            entry.enabled = config.enabled;
            entry.variants = config.variants;
            return entry;
        }
    }
}

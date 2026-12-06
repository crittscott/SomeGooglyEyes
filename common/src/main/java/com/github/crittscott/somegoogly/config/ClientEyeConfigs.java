package com.github.crittscott.somegoogly.config;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfigSet;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.behavior.BehaviorSettings;
import com.github.crittscott.somegoogly.eye.state.SkullEyeState;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

/**
 * Client-side store of the resolved server eye state: the per-entity eye geometry configs, from
 * {@code EyeConfigSyncPacket}, and the current {@code googlyEyesEnabled} master switch and the
 * behavior settings clients run behaviors from, from {@code EyeSettingsPacket}. This store also
 * owns the resolved-view cache used by renderers.
 *
 * <p>Separate from {@link ServerEyeConfigs} to avoid single-player static-state bleed: in SP the
 * integrated server fills the server store and the local sync fills this one independently.
 * Installed maps are immutable snapshots; their mutable model values are owned by this store and
 * must be treated as read-only after installation.
 */
public final class ClientEyeConfigs {

    private static volatile BehaviorSettings behaviors = BehaviorSettings.NONE;
    private static volatile Map<ResourceLocation, RuntimeConfigSet> configs =
            Collections.emptyMap();
    // Defaults to true so a client isn't wrongly suppressed before its first sync from the server
    // lands.
    private static volatile boolean googlyEyesEnabled = true;
    // Nested by entity then a packed (variant, baby) key, mirroring ModelMemo's
    // per-frame-allocation-free
    // pattern: a compound key object would have to be allocated on every call just to probe the
    // cache.
    private static final Map<ResourceLocation, Map<Integer, HeadInfo>> resolved = new HashMap<>();

    private ClientEyeConfigs() {}

    /**
     * The immutable synced map, by entity. Callers may retain the snapshot across replacements but
     * must not mutate its {@link RuntimeConfigSet} values.
     *
     * @return the synced configs, by entity type id
     */
    public static Map<ResourceLocation, RuntimeConfigSet> all() {
        return configs;
    }

    /**
     * Take the server's {@code googlyEyesEnabled} master switch and behavior settings.
     *
     * @param googlyEyesEnabled the server's master switch
     * @param behaviors the server's behavior settings
     */
    public static void applySettings(boolean googlyEyesEnabled, BehaviorSettings behaviors) {
        ClientEyeConfigs.behaviors = behaviors;
        ClientEyeConfigs.googlyEyesEnabled = googlyEyesEnabled;
    }

    /**
     * The server's behavior settings, as of the last sync.
     *
     * @return the synced behavior settings
     */
    public static BehaviorSettings behaviors() {
        return behaviors;
    }

    /**
     * The cached view of {@code config}'s {@code variant} for {@code entity}, created on first use:
     * the whole variant, or for a placed head ({@code placedHead}) only the heads it shows.
     */
    private static HeadInfo cached(
            ResourceLocation entity,
            boolean baby,
            boolean placedHead,
            @Nullable RuntimeConfig config,
            int variant) {
        int key = (variant << 2) | (placedHead ? 2 : 0) | (baby ? 1 : 0);
        Map<Integer, HeadInfo> byVariant = resolved.computeIfAbsent(entity, e -> new HashMap<>());
        HeadInfo cached = byVariant.get(key);
        if (cached != null) {
            return cached;
        }
        HeadInfo created =
                placedHead
                        ? new HeadInfo(config, variant, SkullEyeState.shownOn(entity))
                        : new HeadInfo(config, variant);
        byVariant.put(key, created);
        return created;
    }

    /** Clear everything (e.g. on disconnect) so a previous server's configs don't leak. */
    public static void clear() {
        behaviors = BehaviorSettings.NONE;
        configs = Collections.emptyMap();
        googlyEyesEnabled = true;
        resolved.clear();
    }

    /**
     * Whether the player's own settings let eyes show at all.
     *
     * @return whether the player has not disabled googly eyes
     */
    public static boolean clientShows() {
        return !ClientConfig.DISABLE_GOOGLY_EYES.get();
    }

    /**
     * Whether the player's own settings let eyes show on {@code entity}'s kind: {@link
     * #clientShows()}, and not hidden for that kind or its mod.
     *
     * @param entity the entity type id
     * @return whether the player's settings let eyes show on that kind
     */
    public static boolean clientShows(ResourceLocation entity) {
        return clientShows() && !ClientConfig.isEntityDisabled(entity);
    }

    /**
     * Whether eyes may show on this client at all: the server's master switch and the player's own
     * setting.
     *
     * @return whether eyes may show at all
     */
    public static boolean eyesVisible() {
        return googlyEyesEnabled && clientShows();
    }

    /**
     * Whether eyes may show on this client on {@code entity}'s kind: the server's master switch and
     * {@link #clientShows}.
     *
     * @param entity the entity type id
     * @return whether eyes may show on that kind
     */
    public static boolean eyesVisible(ResourceLocation entity) {
        return googlyEyesEnabled && clientShows(entity);
    }

    /**
     * The server's current {@code googlyEyesEnabled} master switch, as of the last sync.
     *
     * @return whether the server enables googly eyes
     */
    public static boolean googlyEyesEnabled() {
        return googlyEyesEnabled;
    }

    /**
     * Return the entity's config for the requested age, including the age-independent fallback.
     *
     * @param entity the entity type id
     * @param baby whether the entity is a baby
     * @return the config for that age, or {@code null} if the entity type has none
     */
    @Nullable
    public static RuntimeConfig get(ResourceLocation entity, boolean baby) {
        RuntimeConfigSet set = configs.get(entity);
        return set == null ? null : set.get(baby);
    }

    /**
     * Resolve and cache the selected variant for the requested age, for client rendering.
     *
     * @param entity the entity type id
     * @param baby whether the entity is a baby
     * @param variantRoll the entity's random roll used to pick a variant
     * @return the cached view of the selected variant
     */
    public static HeadInfo resolve(ResourceLocation entity, boolean baby, float variantRoll) {
        RuntimeConfig config = get(entity, baby);
        return cached(
                entity,
                baby,
                false,
                config,
                EyeConfigModel.chooseVariantIndex(config, variantRoll));
    }

    /**
     * Resolve and cache the variant a placed head of {@code entity}'s kind shows ({@link
     * SkullEyeState#variantIndex}), viewing only the heads it shows, for client rendering.
     *
     * @param entity the entity type id the head belongs to
     * @param variantRoll the head's random roll used to pick a variant
     * @return the cached view of the head's variant
     */
    public static HeadInfo resolveHead(ResourceLocation entity, float variantRoll) {
        RuntimeConfig config = get(entity, false);
        return cached(
                entity,
                false,
                true,
                config,
                SkullEyeState.variantIndex(entity, config, variantRoll));
    }

    /**
     * Install an immutable top-level snapshot from server synchronization and invalidate every
     * resolved rendering view. The supplied model values become store-owned and must not be mutated
     * afterward.
     *
     * @param next the server's configs, by entity type id
     */
    public static void replaceAll(Map<ResourceLocation, RuntimeConfigSet> next) {
        configs = Map.copyOf(next);
        resolved.clear();
        SomeGooglyCommon.LOGGER.info("Received {} eye configs from the server", configs.size());
    }
}

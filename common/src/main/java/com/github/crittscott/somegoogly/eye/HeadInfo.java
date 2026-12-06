package com.github.crittscott.somegoogly.eye;

import com.github.crittscott.somegoogly.config.EyeConfigModel.HeadConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;

import org.joml.Quaternionf;

import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

/**
 * Resolved view of one entity eye configuration after age and weighted placement-variant selection.
 * Storage, selection, serialization, caching, and rendering transforms are owned by their
 * respective domains; this class only exposes the selected heads and eyes to consumers, keeping
 * each eye's aim once built.
 */
public final class HeadInfo {

    @Nullable private final RuntimeConfig entityConfig;
    private final List<HeadConfig> heads;

    /** Each selected eye's aim, built on first draw so server-side views never compute it. */
    private final Quaternionf[][] orientations;

    /**
     * A view of every head in the selected variant.
     *
     * @param config the selected age's runtime config, or {@code null}
     * @param variantIndex the selected variant's index
     */
    public HeadInfo(@Nullable RuntimeConfig config, int variantIndex) {
        this.entityConfig = config;
        this.heads = headsOfVariant(config, variantIndex);
        this.orientations = new Quaternionf[heads.size()][];
    }

    /**
     * A partial layout's view: only the selected variant's heads that {@code shown} accepts, in
     * order, preserving within-head eye indexes. Every index into this view counts shown heads
     * only.
     *
     * @param config the selected age's runtime config, or {@code null}
     * @param variantIndex the selected variant's index
     * @param shown accepts the heads the partial layout presents
     */
    public HeadInfo(@Nullable RuntimeConfig config, int variantIndex, Predicate<HeadConfig> shown) {
        this.entityConfig = config;
        this.heads = headsOfVariant(config, variantIndex).stream().filter(shown).toList();
        this.orientations = new Quaternionf[heads.size()][];
    }

    /**
     * The selected eye's config appearance.
     *
     * @param headIndex the head's index in this view
     * @param eyeIndex the eye's index on that head
     * @return the eye's appearance
     */
    public EyeAppearance appearanceAt(int headIndex, int eyeIndex) {
        return eyeAt(headIndex, eyeIndex).appearance();
    }

    private EyeDefinition eyeAt(int headIndex, int eyeIndex) {
        return heads.get(headIndex).eyes.get(eyeIndex);
    }

    /**
     * The selected head's model attachment token.
     *
     * @param headIndex the head's index in this view
     * @return the head's attachment token
     */
    public String getAttachToken(int headIndex) {
        return heads.get(headIndex).attachPoint;
    }

    /**
     * How many eyes the selected head carries.
     *
     * @param headIndex the head's index in this view
     * @return the head's eye count
     */
    public int getEyeCount(int headIndex) {
        return heads.get(headIndex).eyes.size();
    }

    /**
     * How many heads the selected variant places eyes on; 0 when {@link #hasConfig()} is false.
     *
     * @return the number of heads in this view
     */
    public int getHeadCount() {
        return hasConfig() ? heads.size() : 0;
    }

    /**
     * Whether this view contains a usable enabled placement variant.
     *
     * @return whether the config is enabled and this view has heads
     */
    public boolean hasConfig() {
        return entityConfig != null && entityConfig.enabled && !heads.isEmpty();
    }

    private static List<HeadConfig> headsOfVariant(
            @Nullable RuntimeConfig config, int variantIndex) {
        if (config == null || config.variants.isEmpty()) {
            return List.of();
        }
        return config.variants.get(variantIndex).heads;
    }

    /**
     * The selected variant's head list; its identity invalidates per-mob trackers.
     *
     * @return the heads in this view
     */
    public List<HeadConfig> headsRef() {
        return heads;
    }

    /**
     * The selected eye's {@link EyePlacement#orientation()}, built once and shared by every draw of
     * this view; callers must not modify it.
     *
     * @param headIndex the head's index in this view
     * @param eyeIndex the eye's index on that head
     * @return the eye's shared orientation
     */
    public Quaternionf orientationAt(int headIndex, int eyeIndex) {
        Quaternionf[] row = orientations[headIndex];
        if (row == null) {
            row = orientations[headIndex] = new Quaternionf[getEyeCount(headIndex)];
        }
        Quaternionf orientation = row[eyeIndex];
        if (orientation == null) {
            orientation = row[eyeIndex] = placementAt(headIndex, eyeIndex).orientation();
        }
        return orientation;
    }

    /**
     * The selected eye's placement.
     *
     * @param headIndex the head's index in this view
     * @param eyeIndex the eye's index on that head
     * @return the eye's placement
     */
    public EyePlacement placementAt(int headIndex, int eyeIndex) {
        return eyeAt(headIndex, eyeIndex).placement();
    }
}

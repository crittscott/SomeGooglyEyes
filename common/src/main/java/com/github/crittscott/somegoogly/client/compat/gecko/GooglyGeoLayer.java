package com.github.crittscott.somegoogly.client.compat.gecko;

import com.github.crittscott.somegoogly.client.GooglyTracker;
import com.github.crittscott.somegoogly.client.compat.SpellbooksCompat;
import com.github.crittscott.somegoogly.client.picker.PickerState;
import com.github.crittscott.somegoogly.client.render.EyeRenderData;
import com.github.crittscott.somegoogly.client.render.GooglyEyeRenderer;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.List;

import javax.annotation.Nullable;

/**
 * GeckoLib render layer that draws googly eyes on named bones (the GeckoLib counterpart of {@code
 * LayerGooglyEyes}). Handles both normal rendering (from synced config, with iris physics) and the
 * picker preview when this entity is the picker's target.
 *
 * <p>The layer works through GeckoLib's <b>per-bone</b> hook, not the whole-model {@link #render}
 * callback: GeckoLib applies the entity's body rotations and model transforms inside its own
 * push/pop and has already popped them by the time {@code render} runs, so only {@link
 * #renderForBone} sees a pose actually positioned at the animated bone. Per-entity gating and bone
 * lookup happen once in {@link #preRender}; {@link #renderForBone} draws on the matching bones;
 * {@link #render} (which GeckoLib calls last) just clears the per-render state.
 *
 * <p>GeckoLib's layer event reaches every entity renderer, projectiles and vehicles included, so
 * the layer is typed on any entity and draws nothing on one that isn't living.
 *
 * <p>Only loaded when GeckoLib is present (referenced via {@code GeckoCompat}).
 *
 * @param <T> the T type
 */
public class GooglyGeoLayer<T extends Entity & GeoAnimatable> extends GeoRenderLayer<T> {

    private final boolean vanillaPartSpace;

    /**
     * State computed in {@link #preRender} for the entity currently being rendered, consumed by
     * {@link #renderForBone}, cleared in {@link #render}. The layer is a per-renderer singleton,
     * but entity rendering is single-threaded and the preRender → renderForBone → render sequence
     * is not interleaved between entities, so one transient slot is safe. {@code null} means "draw
     * nothing".
     */
    @Nullable private Frame frame;

    /** Either a picker preview ({@code preview} true) or normal synced-config rendering. */
    private static final class Frame {
        // Normal rendering: config + per-mob state, with each head's attach token resolved to a
        // bone (null where the token matched no bone in the model currently worn — see Ribbits
        // model swaps).
        @Nullable HeadInfo helper;
        @Nullable AppearanceOverride overrides;
        @Nullable GooglyTracker tracker;
        @Nullable GeoBone[] headBones;

        // Picker preview: the edited variant's previewed eyes with the bone each attaches to, plus
        // the bone carrying the gizmo and the live eye.
        boolean preview;
        @Nullable List<PickerState.ListedEye> savedEyes;
        @Nullable GeoBone[] savedEyeBones;
        @Nullable GeoBone gizmoBone;
    }

    /**
     * Create the eye layer for a GeckoLib renderer.
     *
     * @param renderer the renderer the layer draws for
     */
    public GooglyGeoLayer(GeoRenderer<T> renderer) {
        super(renderer);
        this.vanillaPartSpace = SpellbooksCompat.isHybridRenderer(renderer.getClass().getName());
    }

    @Override
    // extract supplies helper and tracker together; this initializes only the chosen frame group.
    @SuppressWarnings("NullAway")
    public void preRender(
            PoseStack poseStack,
            T animatable,
            BakedGeoModel bakedModel,
            @Nullable RenderType renderType,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            float partialTick,
            int packedLight,
            int packedOverlay) {
        this.frame = null;
        if (!(animatable instanceof LivingEntity living)) {
            return;
        }
        EyeRenderData data = EyeRenderData.extract(living, partialTick);

        if (data.pickerTarget()) {
            Frame frame = new Frame();
            frame.preview = true;
            frame.savedEyes = PickerState.previewEyes();
            frame.savedEyeBones = new GeoBone[frame.savedEyes.size()];
            for (int i = 0; i < frame.savedEyes.size(); i++) {
                frame.savedEyeBones[i] = GeoBones.findBone(bakedModel, frame.savedEyes.get(i).part);
            }
            if (PickerState.currentPart() != null) {
                frame.gizmoBone = GeoBones.findBone(bakedModel, PickerState.currentPart());
            }
            this.frame = frame;
            return;
        }

        // Shared gate (client disables, has-eyes, invisibility, usable config) — see
        // LayerGooglyEyes.
        HeadInfo helper = data.helper();
        if (helper == null) {
            return;
        }

        Frame frame = new Frame();
        frame.helper = helper;
        frame.tracker = data.tracker();
        // Per-mob appearance overrides (dye / redstone / harvested-eye item / slimy eye) come from
        // the tracker, which ClientNetworkHandler keeps current.
        frame.overrides = frame.tracker.overrides;
        frame.headBones = new GeoBone[helper.getHeadCount()];
        for (int h = 0; h < frame.headBones.length; h++) {
            frame.headBones[h] = GeoBones.findBone(bakedModel, helper.getAttachToken(h));
        }
        this.frame = frame;
    }

    @Override
    public void renderForBone(
            PoseStack poseStack,
            T animatable,
            GeoBone bone,
            RenderType renderType,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            float partialTick,
            int packedLight,
            int packedOverlay) {
        Frame frame = this.frame;
        if (frame == null) {
            return;
        }
        if (vanillaPartSpace) {
            poseStack.pushPose();
            SpellbooksCompat.applyPartSpace(
                    poseStack, bone.getPivotX(), bone.getPivotY(), bone.getPivotZ());
        }
        boolean drew =
                frame.preview
                        ? renderPreviewAt(
                                poseStack, bone, frame, bufferSource, packedLight, packedOverlay)
                        : renderEyesAt(
                                poseStack,
                                bone,
                                frame,
                                bufferSource,
                                packedLight,
                                packedOverlay,
                                partialTick);
        if (vanillaPartSpace) {
            poseStack.popPose();
        }
        if (drew) {
            // renderForBone contract: we rendered into our own RenderTypes, so restore the model's
            // buffer.
            bufferSource.getBuffer(renderType);
        }
    }

    @Override
    public void render(
            PoseStack poseStack,
            T animatable,
            BakedGeoModel bakedModel,
            @Nullable RenderType renderType,
            MultiBufferSource bufferSource,
            @Nullable VertexConsumer buffer,
            float partialTick,
            int packedLight,
            int packedOverlay) {
        // All bones have rendered; drop the per-render state so no entity/tracker refs outlive the
        // frame.
        this.frame = null;
    }

    // Only normal frames reach this method; preRender initializes their helper, tracker and bones.
    @SuppressWarnings("NullAway")
    private boolean renderEyesAt(
            PoseStack poseStack,
            GeoBone bone,
            Frame frame,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            float partialTick) {
        boolean drew = false;
        for (int h = 0; h < frame.headBones.length; h++) {
            if (frame.headBones[h] != bone) {
                continue;
            }
            drew |=
                    GooglyEyeRenderer.renderHead(
                            poseStack,
                            bufferSource,
                            packedLight,
                            packedOverlay,
                            frame.tracker.eyes[h],
                            frame.helper,
                            frame.overrides,
                            h,
                            partialTick);
        }
        return drew;
    }

    // Only preview frames reach this method; preRender initializes their saved eyes and bones.
    @SuppressWarnings("NullAway")
    private boolean renderPreviewAt(
            PoseStack poseStack,
            GeoBone bone,
            Frame frame,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {
        boolean drew = false;
        for (int i = 0; i < frame.savedEyeBones.length; i++) {
            if (frame.savedEyeBones[i] != bone) {
                continue;
            }
            GooglyEyeRenderer.renderPreviewEye(
                    poseStack,
                    bufferSource,
                    packedLight,
                    packedOverlay,
                    frame.savedEyes.get(i).eye);
            drew = true;
        }
        if (frame.gizmoBone == bone) {
            GooglyEyeRenderer.renderPreviewPlacement(
                    poseStack, bufferSource, packedLight, packedOverlay);
            drew = true;
        }
        return drew;
    }
}

package com.github.crittscott.somegoogly.client.compat.gecko;

import com.github.crittscott.somegoogly.client.GooglyTracker;
import com.github.crittscott.somegoogly.client.picker.EyeDraft;
import com.github.crittscott.somegoogly.client.picker.PickerState;
import com.github.crittscott.somegoogly.client.render.EyeRenderData;
import com.github.crittscott.somegoogly.client.render.GooglyEyeRenderer;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import org.jspecify.annotations.Nullable;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.PerBoneRender;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Captures eye and picker data during GeckoLib render-state extraction, then registers submission
 * tasks at the animated attachment bones. Loaded only when GeckoLib is present.
 *
 * @param <T> the animatable entity type
 * @param <R> the entity render state type
 */
public final class GooglyGeoLayer<
                T extends Entity & GeoAnimatable, R extends EntityRenderState & GeoRenderState>
        extends GeoRenderLayer<T, Void, R> {

    private static final DataTicket<Frame> FRAME =
            DataTicket.create("somegoogly:eyes", Frame.class);

    /**
     * Create the layer for {@code renderer}.
     *
     * @param renderer the renderer this layer draws on
     */
    public GooglyGeoLayer(GeoRenderer<T, Void, R> renderer) {
        super(renderer);
    }

    /**
     * Data belongs to one extracted render state, never to the renderer's shared layer. A normal
     * frame fills helper, overrides, tracker and headBones; a preview frame fills the picker
     * fields. Bones are null where a token matched no bone in the model currently worn.
     */
    private static final class Frame {
        @Nullable EyeDraft currentEye;
        @Nullable String currentPart;
        @Nullable GeoBone gizmoBone;
        @Nullable GeoBone @Nullable [] headBones;
        @Nullable HeadInfo helper;
        @Nullable AppearanceOverride overrides;
        float partialTick;
        boolean preview;
        @Nullable GeoBone @Nullable [] savedEyeBones;
        @Nullable List<PickerState.ListedEye> savedEyes;
        @Nullable GooglyTracker tracker;
    }

    // addRenderData fills the frame group this method reads: the picker fields for a preview frame,
    // the helper for a normal one.
    @SuppressWarnings("NullAway")
    @Override
    public void addPerBoneRender(
            RenderPassInfo<R> renderPassInfo, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
        Frame frame = renderPassInfo.getGeckolibData(FRAME);
        if (frame == null) {
            return;
        }
        BakedGeoModel bakedModel = renderPassInfo.model();
        Set<GeoBone> bones = Collections.newSetFromMap(new IdentityHashMap<>());
        if (frame.preview) {
            frame.savedEyeBones = new GeoBone[frame.savedEyes.size()];
            for (int i = 0; i < frame.savedEyes.size(); i++) {
                String part = frame.savedEyes.get(i).part;
                if (part != null) {
                    frame.savedEyeBones[i] = GeoBones.findBone(bakedModel, part);
                    bones.add(frame.savedEyeBones[i]);
                }
            }
            if (frame.currentPart != null) {
                frame.gizmoBone = GeoBones.findBone(bakedModel, frame.currentPart);
                bones.add(frame.gizmoBone);
            }
        } else {
            frame.headBones = new GeoBone[frame.helper.getHeadCount()];
            for (int h = 0; h < frame.headBones.length; h++) {
                frame.headBones[h] = GeoBones.findBone(bakedModel, frame.helper.getAttachToken(h));
                bones.add(frame.headBones[h]);
            }
        }
        bones.remove(null);
        for (GeoBone bone : bones) {
            consumer.accept(
                    bone,
                    (pass, attachment, collector) -> {
                        // GeckoLib hands per-bone tasks a pose at the bone's pivot; eye offsets are
                        // measured from the bone's frame at the model origin, so step back off the
                        // pivot.
                        attachment.translateAwayFromPivotPoint(pass.poseStack());
                        if (frame.preview) {
                            renderPreviewAt(
                                    pass.poseStack(),
                                    attachment,
                                    frame,
                                    collector,
                                    pass.packedLight(),
                                    pass.packedOverlay());
                        } else {
                            renderEyesAt(
                                    pass.poseStack(),
                                    attachment,
                                    frame,
                                    collector,
                                    pass.packedLight(),
                                    pass.packedOverlay(),
                                    frame.partialTick);
                        }
                    });
        }
    }

    // extract supplies helper and tracker together. A null frame is this ticket's "draw nothing",
    // which addPerBoneRender checks before reading the frame.
    @SuppressWarnings("NullAway")
    @Override
    public void addRenderData(
            T animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        Frame frame = null;
        if (animatable instanceof LivingEntity living) {
            EyeRenderData data = EyeRenderData.extract(living, partialTick);
            if (data.pickerTarget()) {
                frame = new Frame();
                frame.preview = true;
                frame.currentPart = PickerState.currentPart();
                EyeDraft draft = PickerState.currentEye();
                frame.currentEye = draft == null ? null : draft.copy();
                frame.savedEyes = new ArrayList<>();
                for (PickerState.ListedEye eye : PickerState.previewEyes()) {
                    frame.savedEyes.add(new PickerState.ListedEye(eye.part, eye.eye.copy()));
                }
            } else if (data.helper() != null) {
                frame = new Frame();
                frame.helper = data.helper();
                frame.tracker = data.tracker();
                frame.overrides = frame.tracker.overrides;
                frame.partialTick = partialTick;
            }
        }
        renderState.addGeckolibData(FRAME, frame);
    }

    // Only normal frames reach this method; addRenderData and addPerBoneRender fill their helper,
    // tracker and bones.
    @SuppressWarnings("NullAway")
    private void renderEyesAt(
            PoseStack poseStack,
            GeoBone bone,
            Frame frame,
            SubmitNodeCollector collector,
            int packedLight,
            int packedOverlay,
            float partialTick) {
        for (int h = 0; h < frame.headBones.length; h++) {
            if (frame.headBones[h] != bone) {
                continue;
            }
            GooglyEyeRenderer.renderHead(
                    poseStack,
                    collector,
                    packedLight,
                    packedOverlay,
                    frame.tracker.eyes[h],
                    frame.helper,
                    frame.overrides,
                    h,
                    partialTick);
        }
    }

    // Only preview frames reach this method; addRenderData and addPerBoneRender fill their saved
    // eyes and bones.
    @SuppressWarnings("NullAway")
    private void renderPreviewAt(
            PoseStack poseStack,
            GeoBone bone,
            Frame frame,
            SubmitNodeCollector collector,
            int packedLight,
            int packedOverlay) {
        for (int i = 0; i < frame.savedEyeBones.length; i++) {
            if (frame.savedEyeBones[i] != bone) {
                continue;
            }
            GooglyEyeRenderer.renderPreviewEye(
                    poseStack, collector, packedLight, packedOverlay, frame.savedEyes.get(i).eye);
        }
        if (frame.gizmoBone == bone) {
            GooglyEyeRenderer.renderPreviewPlacement(
                    poseStack, collector, packedLight, packedOverlay, frame.currentEye);
        }
    }
}

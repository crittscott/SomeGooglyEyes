package com.github.crittscott.somegoogly.client.render;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.client.GooglyTracker;
import com.github.crittscott.somegoogly.client.PresentationEyes;
import com.github.crittscott.somegoogly.client.picker.EyeDraft;
import com.github.crittscott.somegoogly.client.picker.Gizmo;
import com.github.crittscott.somegoogly.client.picker.PickerState;
import com.github.crittscott.somegoogly.eye.EyeAppearance;
import com.github.crittscott.somegoogly.eye.EyePlacement;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.github.crittscott.somegoogly.eye.state.EyeColor;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix3f;
import org.jspecify.annotations.Nullable;

/**
 * The mod's one eye-drawing path: mob eyes for both render layers (the vanilla {@link
 * LayerGooglyEyes} and the GeckoLib {@code GooglyGeoLayer}), picker previews, and the 3D eye item
 * all draw through {@link #drawEye}. Keeping the appearance overrides (dye / harvested-eye item /
 * slimy eye / NBT) here means a mob looks the same whether its model is vanilla or GeckoLib.
 *
 * <p>This class only <b>renders</b>: the active behavior was already folded into the eye's
 * simulated state by {@link GooglyTracker} (pupil physics + spring, plus the grow/blink/color
 * overlays), so here we just read that per-eye state, interpolate it by {@code partialTicks}, and
 * draw. There is no behavior logic on the render thread.
 *
 * <p>The caller is responsible only for moving the pose into the head's animated attachment space;
 * this class handles everything from the eye's own offset/rotation inward. Each part is submitted
 * as custom geometry at its finished pose, with its colors and pupil position copied into the
 * callback, because the callbacks run only after the whole frame has been submitted.
 */
public final class GooglyEyeRenderer {

    // TEX precedes the RENDER_TYPE constants by necessity: their initializers read it by simple
    // name, and a forward reference there is a compile error (JLS 8.3.3).
    private static final Identifier TEX =
            Identifier.fromNamespaceAndPath(
                    SomeGooglyCommon.MOD_ID, "textures/model/modelgooglyeye.png");
    /** The eye texture's ordinary cutout render type. */
    public static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEX);
    /** The eye texture's emissive render type, for glowing eyes. */
    public static final RenderType RENDER_TYPE_EYES = RenderTypes.eyes(TEX);

    // Scratch space reused by captureGravity across every eye, every frame: submission runs on the
    // render thread and one call finishes before the next starts (mirrors GooglyTracker's static
    // INFLUENCE), so mutating these in place instead of allocating fresh JOML objects is safe.
    private static final Matrix3f GRAVITY_POSE = new Matrix3f();
    // Per-eye color scratch for drawAnimatedEye, under the same reasoning; drawEye copies the
    // colors before anything is submitted.
    private static final float[] CORNEA = new float[3];
    private static final float[] IRIS = new float[3];

    /** The pupil of an eye drawn without a simulation. */
    private static final GooglyTracker.EyeInfo REST = rest();

    private GooglyEyeRenderer() {}

    /**
     * Capture the eye plane for the next physics tick after composing the eye pose and before
     * expression scaling. The pupil's gravity mode selects world-down or GUI screen-down and
     * determines whether display scale is removed. Only the first draw after a tick captures.
     *
     * @param pose the pose stack at the eye's pupil plane
     * @param eyeInfo the eye whose gravity is captured
     */
    public static void captureGravity(PoseStack pose, GooglyTracker.EyeInfo eyeInfo) {
        if (!eyeInfo.poseStale) {
            return;
        }
        GRAVITY_POSE.set(pose.last().pose());
        // Submitted entity/item poses are in world space; the camera is applied later.
        eyeInfo.capturePose(GRAVITY_POSE);
    }

    /**
     * Draw one simulated eye at the current pose, which sits at the eye's center in its pupil
     * plane, at its configured {@code eyeScale}, {@code depth} multiplier, and pupil size {@code
     * irisScale}. Reads the eye's already-simulated state (the behavior, if any, was folded in by
     * its simulator) and interpolates it by {@code partialTicks}: grow scales the whole eye, blink
     * and the squints squash it, the tints blend its colors, love and the creepy pulse swell the
     * pupil, and a sleeping villager's lids are drawn over it last. Leaves the pose stack as it
     * found it.
     *
     * @param pose the pose stack at the eye's center in its pupil plane
     * @param collector the buffers to draw into
     * @param packedLight the packed light to draw with
     * @param overlay the packed overlay texture coordinates
     * @param eyeInfo the eye's simulated pupil state
     * @param eyeScale the eye's configured size
     * @param depth the eye's thickness multiplier along its look axis
     * @param cornea the configured cornea color
     * @param iris the configured iris color
     * @param irisScale pupil size relative to the eye
     * @param glow whether the eye glows
     * @param partialTicks this frame's partial tick
     */
    public static void drawAnimatedEye(
            PoseStack pose,
            SubmitNodeCollector collector,
            int packedLight,
            int overlay,
            GooglyTracker.EyeInfo eyeInfo,
            float eyeScale,
            float depth,
            EyeColor cornea,
            EyeColor iris,
            float irisScale,
            boolean glow,
            float partialTicks) {
        pose.pushPose();
        float eyeScaleMul = Mth.lerp(partialTicks, eyeInfo.prevScaleMul, eyeInfo.scaleMul);
        float squashY = Mth.lerp(partialTicks, eyeInfo.prevSquashY, eyeInfo.squashY);
        float scale = eyeScale * eyeScaleMul;
        pose.scale(scale, scale * squashY, scale * ModelGooglyEye.BASE_DEPTH * depth);

        CORNEA[0] = cornea.r();
        CORNEA[1] = cornea.g();
        CORNEA[2] = cornea.b();
        // Color-change behavior blends the cornea toward its target color.
        if (eyeInfo.tintColor != null) {
            float tintAmount = Mth.lerp(partialTicks, eyeInfo.prevTintAmount, eyeInfo.tintAmount);
            if (tintAmount > 0F) {
                for (int c = 0; c < 3; c++) {
                    CORNEA[c] = Mth.lerp(tintAmount, CORNEA[c], eyeInfo.tintColor[c]);
                }
            }
        }
        IRIS[0] = iris.r();
        IRIS[1] = iris.g();
        IRIS[2] = iris.b();
        // Anger blends the pupil toward red.
        float irisTintAmount =
                Mth.lerp(partialTicks, eyeInfo.prevIrisTintAmount, eyeInfo.irisTintAmount);
        if (irisTintAmount > 0F) {
            EyeColor angry = GooglyTracker.ANGER_IRIS_COLOR;
            IRIS[0] = Mth.lerp(irisTintAmount, IRIS[0], angry.r());
            IRIS[1] = Mth.lerp(irisTintAmount, IRIS[1], angry.g());
            IRIS[2] = Mth.lerp(irisTintAmount, IRIS[2], angry.b());
        }

        // Pupil position: the physics delta, which already includes any behavior spring. The
        // simulation keeps it inside the unit disk (the full cornea circle once mapped), so no
        // clamp is needed here.
        float irisX = Mth.lerp(partialTicks, eyeInfo.prevDeltaX, eyeInfo.deltaX);
        float irisY = Mth.lerp(partialTicks, eyeInfo.prevDeltaY, eyeInfo.deltaY);
        // Love and the creepy pulse swell the pupil, capped where it fills the cornea; the cap
        // never shrinks a configured size.
        float irisScaleMul = Mth.lerp(partialTicks, eyeInfo.prevIrisScaleMul, eyeInfo.irisScaleMul);
        float pupilScale =
                Math.min(
                        irisScale * irisScaleMul,
                        Math.max(irisScale, ModelGooglyEye.MAX_PUPIL_SIZE));
        drawEye(
                pose,
                collector,
                packedLight,
                overlay,
                CORNEA,
                IRIS,
                pupilScale,
                irisX,
                irisY,
                glow);

        // A sleeping villager's lids close over the eye from above and below. They never glow:
        // drawn only in the cutout pass, they hide the glow behind them by depth.
        float lid = Mth.lerp(partialTicks, eyeInfo.prevLid, eyeInfo.lid);
        if (lid > 0F) {
            EyeColor lidColor = GooglyTracker.SLEEP_LID_COLOR;
            collector.submitCustomGeometry(
                    pose,
                    RENDER_TYPE,
                    (eyePose, buffer) ->
                            ModelGooglyEye.renderLids(
                                    eyePose,
                                    buffer,
                                    packedLight,
                                    overlay,
                                    lidColor.r(),
                                    lidColor.g(),
                                    lidColor.b(),
                                    1F,
                                    lid));
        }

        pose.popPose();
    }

    /**
     * Draw one eye at the current pose, already scaled to the eye's size: the cornea, the iris
     * scaled by {@code irisScale} and offset to {@code (irisX, irisY)} in the unit disk, and, when
     * {@code glow} is set, the same two parts again in the emissive render type. Every eye the mod
     * draws (mob, picker preview, item) comes through here.
     *
     * @param pose the pose stack at the eye, scaled to its size
     * @param collector the buffers to draw into
     * @param packedLight the packed light to draw with
     * @param overlay the packed overlay texture coordinates
     * @param cornea the cornea color as red, green, blue
     * @param iris the iris color as red, green, blue
     * @param irisScale pupil size relative to the eye
     * @param irisX the pupil's X in the unit disk
     * @param irisY the pupil's Y in the unit disk
     * @param glow whether to draw the emissive pass too
     */
    public static void drawEye(
            PoseStack pose,
            SubmitNodeCollector collector,
            int packedLight,
            int overlay,
            float[] cornea,
            float[] iris,
            float irisScale,
            float irisX,
            float irisY,
            boolean glow) {
        float[] corneaColor = cornea.clone();
        float[] irisColor = iris.clone();
        drawPass(
                pose,
                collector,
                RENDER_TYPE,
                packedLight,
                overlay,
                corneaColor,
                irisColor,
                irisScale,
                irisX,
                irisY);
        if (glow) {
            drawPass(
                    pose,
                    collector,
                    RENDER_TYPE_EYES,
                    packedLight,
                    overlay,
                    corneaColor,
                    irisColor,
                    irisScale,
                    irisX,
                    irisY);
        }
    }

    private static void drawPass(
            PoseStack pose,
            SubmitNodeCollector collector,
            RenderType renderType,
            int packedLight,
            int overlay,
            float[] cornea,
            float[] iris,
            float irisScale,
            float irisX,
            float irisY) {
        collector.submitCustomGeometry(
                pose,
                renderType,
                (eyePose, buffer) ->
                        ModelGooglyEye.renderCornea(
                                eyePose,
                                buffer,
                                packedLight,
                                overlay,
                                cornea[0],
                                cornea[1],
                                cornea[2],
                                1F));
        pose.pushPose();
        pose.scale(irisScale, irisScale, 1F);
        collector.submitCustomGeometry(
                pose,
                renderType,
                (eyePose, buffer) ->
                        ModelGooglyEye.renderIris(
                                eyePose,
                                buffer,
                                packedLight,
                                overlay,
                                iris[0],
                                iris[1],
                                iris[2],
                                1F,
                                irisX,
                                irisY,
                                irisScale));
        pose.popPose();
    }

    /**
     * Draw the eyes extracted onto {@code state} in the hull model's space, which already includes
     * vanilla yaw, damage rocking, and bubble rotation. The caller retains the hull pose; ordinary
     * boat rendering and water masking stay with vanilla.
     *
     * @param state the boat render state the eyes were extracted onto
     * @param pose the pose stack in the hull model's space
     * @param buffers the buffers to draw into
     * @param light the packed light to draw with
     */
    // boatEyes returns only configured presentations, with helper and snapshot supplied together.
    @SuppressWarnings("NullAway")
    public static void renderBoat(
            BoatRenderState state, PoseStack pose, SubmitNodeCollector buffers, int light) {
        PresentationEyes.Draw draw = ((PresentationEyes.Holder) state).somegoogly$draw();
        PresentationEyes eyes = draw.eyes();
        if (eyes == null) {
            return;
        }
        for (int part : eyes.parts) {
            renderHead(
                    pose,
                    buffers,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    eyes.eyes[part],
                    eyes.helper,
                    eyes.snapshot.properties(),
                    part,
                    draw.partialTick());
        }
    }

    /**
     * Draw a single eye, simulated by {@code eyeInfo}, applying both the per-mob (or per-head)
     * {@code overrides} and the active behavior. The pose is expected to already sit in the head's
     * attachment space; this method applies the eye's own offset/rotation/scale within its own
     * push/pop, so it leaves the pose stack as it found it.
     */
    private static void renderEye(
            PoseStack pose,
            SubmitNodeCollector collector,
            int packedLight,
            int overlay,
            GooglyTracker.EyeInfo eyeInfo,
            HeadInfo helper,
            AppearanceOverride overrides,
            int headIndex,
            int eyeIndex,
            float partialTicks) {
        pose.pushPose();

        // Placement (geometry) from config; effective appearance is config with the per-mob
        // override on top.
        EyePlacement placement = helper.placementAt(headIndex, eyeIndex);
        EyeAppearance look = helper.appearanceAt(headIndex, eyeIndex).overlay(overrides);

        // Eye offset in head-local coordinates, then the eye's own aim (not the head's) about its
        // center.
        Vec3 position = placement.position();
        pose.translate(position.x, position.y, position.z);
        pose.mulPose(helper.orientationAt(headIndex, eyeIndex));

        // The pose now sits in this eye's pupil plane (post offset + aim, pre-scale): capture which
        // way world-down points here, for the next tick's gravity. This is the one spot that knows
        // the eye's fully-animated orientation.
        if (eyeInfo != REST) {
            captureGravity(pose, eyeInfo);
        }

        drawAnimatedEye(
                pose,
                collector,
                packedLight,
                overlay,
                eyeInfo,
                placement.eyeScale(),
                placement.depth(),
                look.cornea(),
                look.iris(),
                placement.irisScale(),
                look.glow(),
                partialTicks);

        pose.popPose();
    }

    /**
     * Draw head {@code head}'s visible eyes at the current pose, which sits in that head's
     * attachment space, each simulated by its entry in {@code row}, or at rest when {@code row} is
     * {@code null}.
     *
     * @param pose the pose stack in the head's attachment space
     * @param collector the buffers to draw into
     * @param packedLight the packed light to draw with
     * @param overlay the packed overlay texture coordinates
     * @param row the head's simulated pupils by eye index, or {@code null} to draw them at rest
     * @param helper the resolved eye placement
     * @param overrides the per-mob appearance laid over the configured one
     * @param head index of the head to draw
     * @param partialTicks this frame's partial tick
     */
    public static void renderHead(
            PoseStack pose,
            SubmitNodeCollector collector,
            int packedLight,
            int overlay,
            GooglyTracker.EyeInfo @Nullable [] row,
            HeadInfo helper,
            AppearanceOverride overrides,
            int head,
            float partialTicks) {
        int eyeCount = helper.getEyeCount(head);
        for (int eye = 0; eye < eyeCount; eye++) {
            if (helper.placementAt(head, eye).eyeScale() > 0F) {
                renderEye(
                        pose,
                        collector,
                        packedLight,
                        overlay,
                        row == null ? REST : row[eye],
                        helper,
                        overrides,
                        head,
                        eye,
                        partialTicks);
            }
        }
    }

    /**
     * Draw a picker draft eye as a static preview (centered iris, no physics) at the current pose,
     * which the caller has already moved into the draft's attachment space. Used by both the
     * vanilla and the GeckoLib eye layers.
     *
     * @param pose the pose stack in the draft's attachment space
     * @param collector the buffers to draw into
     * @param packedLight the packed light to draw with
     * @param overlay the packed overlay texture coordinates
     * @param eye the draft eye to draw
     */
    public static void renderPreviewEye(
            PoseStack pose,
            SubmitNodeCollector collector,
            int packedLight,
            int overlay,
            EyeDraft eye) {
        pose.pushPose();
        pose.translate(eye.position[0], eye.position[1], eye.position[2]);
        pose.mulPose(EyePlacement.orientation(eye.inclination, eye.azimuth));
        float scale = eye.eyeScale;
        pose.scale(scale, scale, scale * ModelGooglyEye.BASE_DEPTH * eye.depth);
        drawEye(
                pose,
                collector,
                packedLight,
                overlay,
                eye.corneaColors,
                eye.irisColors,
                eye.irisScale,
                0F,
                0F,
                eye.glows);
        pose.popPose();
    }

    /**
     * Draw the picker's selection gizmo and, when one is being shaped, the live draft eye, at the
     * current pose, which the caller has already moved into the active part's attachment space.
     *
     * @param pose the pose stack in the active part's attachment space
     * @param collector the buffers to draw into
     * @param packedLight the packed light to draw with
     * @param overlay the packed overlay texture coordinates
     */
    public static void renderPreviewPlacement(
            PoseStack pose, SubmitNodeCollector collector, int packedLight, int overlay) {
        renderPreviewPlacement(pose, collector, packedLight, overlay, PickerState.currentEye());
    }

    /**
     * Draw the gizmo and a draft supplied by the caller's render state.
     *
     * @param pose the pose stack, already moved into the active part's attachment space
     * @param collector the packed light coordinates
     * @param packedLight the packed light coordinates
     * @param overlay the packed overlay coordinates
     * @param draft the draft eye to draw, or {@code null} for none
     */
    public static void renderPreviewPlacement(
            PoseStack pose,
            SubmitNodeCollector collector,
            int packedLight,
            int overlay,
            @Nullable EyeDraft draft) {
        Gizmo.draw(pose, collector);
        if (draft != null) {
            renderPreviewEye(pose, collector, packedLight, overlay, draft);
        }
    }

    private static GooglyTracker.EyeInfo rest() {
        GooglyTracker.EyeInfo rest = new GooglyTracker.EyeInfo();
        rest.deltaY = 0F;
        rest.prevDeltaY = 0F;
        return rest;
    }
}

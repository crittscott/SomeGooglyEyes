package com.github.crittscott.somegoogly.mixin.common.client;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.PresentationEyes;
import com.github.crittscott.somegoogly.client.render.GooglyEyeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.world.entity.vehicle.AbstractBoat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Carries a boat's eyes through render-state extraction and draws them before vanilla restores the
 * composed hull pose. No loader has a render event for non-living entities that exposes that pose,
 * and a render layer exists only for living entities.
 */
@Mixin(AbstractBoatRenderer.class)
abstract class BoatRendererMixin {

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method =
                    "render(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;"
                            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V",
                            ordinal = 0))
    private void somegoogly$drawBoatEyes(
            BoatRenderState state,
            PoseStack pose,
            MultiBufferSource buffers,
            int light,
            CallbackInfo callback) {
        GooglyEyeRenderer.renderBoat(state, pose, buffers, light);
    }

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method =
                    "extractRenderState(Lnet/minecraft/world/entity/vehicle/AbstractBoat;"
                            + "Lnet/minecraft/client/renderer/entity/state/BoatRenderState;F)V",
            at = @At("TAIL"))
    private void somegoogly$extractBoatEyes(
            AbstractBoat boat, BoatRenderState state, float partialTick, CallbackInfo callback) {
        ((PresentationEyes.Holder) state)
                .somegoogly$setDraw(
                        PresentationEyes.Draw.of(ClientEyeRuntime.boatEyes(boat), partialTick));
    }
}

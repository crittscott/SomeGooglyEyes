package com.github.crittscott.somegoogly.mixin.common.client;

import com.github.crittscott.somegoogly.client.render.EyeRenderData;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Takes each living entity's eye decision while its render state is extracted, the last point that
 * sees the entity itself. No loader has an event for render-state extraction.
 */
@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method =
                    "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;"
                            + "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void somegoogly$extractEyeData(
            LivingEntity entity,
            LivingEntityRenderState state,
            float partialTick,
            CallbackInfo callback) {
        ((EyeRenderData.Holder) state)
                .somegoogly$setEyeData(EyeRenderData.extract(entity, partialTick));
    }
}

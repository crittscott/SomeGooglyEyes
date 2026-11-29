package com.github.crittscott.somegoogly.mixin.common.client;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.render.SkullEyeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Head items draw through vanilla's built-in item renderer, which reaches the same head-model draw
 * as placed heads; bracketing each head item it draws lets {@link SkullEyeRenderer} give that item
 * its eyes.
 */
@Mixin(BlockEntityWithoutLevelRenderer.class)
abstract class HeadItemRendererMixin {

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(method = "renderByItem", at = @At("HEAD"))
    private void somegoogly$beginItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            CallbackInfo callback) {
        ClientEyeRuntime.beginHeadItem(stack);
    }

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(method = "renderByItem", at = @At("RETURN"))
    private void somegoogly$endItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            CallbackInfo callback) {
        ClientEyeRuntime.endHeadItem(stack);
    }
}

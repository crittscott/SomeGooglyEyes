package com.github.crittscott.somegoogly.mixin.common.client;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.world.entity.decoration.ItemFrame;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Supplies frame identity only during the contained item's draw, after vanilla's mounting
 * transforms. The Forge and NeoForge frame-item render events fire before the draw with no matching
 * event after it, and Fabric has none, so one bracket serves every loader.
 */
@Mixin(ItemFrameRenderer.class)
abstract class ItemFrameRendererMixin {

    private static final String DRAW_ITEM =
            "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic("
                    + "Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;II"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;"
                    + "Lnet/minecraft/world/level/Level;I)V";
    private static final String RENDER =
            "render(Lnet/minecraft/world/entity/decoration/ItemFrame;FF"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(method = RENDER, at = @At(value = "INVOKE", target = DRAW_ITEM))
    private void somegoogly$beginFrame(
            ItemFrame frame,
            float yaw,
            float partialTick,
            PoseStack pose,
            MultiBufferSource buffer,
            int light,
            CallbackInfo callback) {
        ClientEyeRuntime.beginFrame(frame, partialTick);
    }

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(method = RENDER, at = @At(value = "INVOKE", target = DRAW_ITEM, shift = At.Shift.AFTER))
    private void somegoogly$endFrame(
            ItemFrame frame,
            float yaw,
            float partialTick,
            PoseStack pose,
            MultiBufferSource buffer,
            int light,
            CallbackInfo callback) {
        ClientEyeRuntime.endItemDraw();
    }
}

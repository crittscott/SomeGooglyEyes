package com.github.crittscott.somegoogly.mixin.common.client;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.render.SkullEyeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * No loader has a block-entity renderer hook, so placed heads' eyes ride vanilla's head renderer:
 * the placed-head draw is bracketed for {@link SkullEyeRenderer}, which draws the eyes right after
 * the shared model draw.
 */
@Mixin(SkullBlockRenderer.class)
abstract class SkullBlockRendererMixin {

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method =
                    "render(Lnet/minecraft/world/level/block/entity/SkullBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"))
    private void somegoogly$beginHead(
            SkullBlockEntity skull,
            float partialTick,
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPosition,
            CallbackInfo callback) {
        ClientEyeRuntime.beginHead(skull, partialTick);
    }

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method = "renderSkull",
            at =
                    @At(
                            value = "INVOKE",
                            shift = At.Shift.AFTER,
                            target =
                                    "Lnet/minecraft/client/model/SkullModelBase;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
    private static void somegoogly$drawEyes(
            @Nullable Direction direction,
            float yRot,
            float mouthAnimation,
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            SkullModelBase model,
            RenderType renderType,
            CallbackInfo callback) {
        SkullEyeRenderer.render(pose, bufferSource, packedLight, model);
    }

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method =
                    "render(Lnet/minecraft/world/level/block/entity/SkullBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/world/phys/Vec3;)V",
            at = @At("RETURN"))
    private void somegoogly$endHead(
            SkullBlockEntity skull,
            float partialTick,
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPosition,
            CallbackInfo callback) {
        ClientEyeRuntime.endItemDraw();
    }
}

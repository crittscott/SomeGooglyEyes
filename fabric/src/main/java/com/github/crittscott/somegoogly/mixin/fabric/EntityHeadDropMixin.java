package com.github.crittscott.somegoogly.mixin.fabric;

import com.github.crittscott.somegoogly.item.EyeItemService;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric has no drop-collection event, and a mob's head reaches the world two ways: a
 * charged-creeper kill and a loot table (the wither skeleton's). Both end in {@code
 * spawnAtLocation}, so a dying living entity's drops are offered to {@link
 * EyeItemService#markHeadDrop} there, the counterpart of NeoForge's and Forge's {@code
 * LivingDropsEvent} collection.
 */
@Mixin(Entity.class)
abstract class EntityHeadDropMixin {

    // Mixin invokes this handler; unused parameters preserve its injection signature.
    @SuppressWarnings({"UnusedMethod", "UnusedVariable"})
    @Inject(
            method =
                    "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"))
    private void somegoogly$markHeadDrop(
            ServerLevel level,
            ItemStack stack,
            float offsetY,
            CallbackInfoReturnable<ItemEntity> callback) {
        if ((Object) this instanceof LivingEntity living && living.isDeadOrDying()) {
            EyeItemService.markHeadDrop(living, stack);
        }
    }
}

package com.github.crittscott.somegoogly.platform.fabric;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Fabric has no item-destroyed event, so there is no one to report to. */
public final class ItemDestructionImpl {

    private ItemDestructionImpl() {}

    /**
     * Does nothing: Fabric has no item-destroyed event to post.
     *
     * @param player the player whose tool broke
     * @param original a copy of the stack before it broke
     * @param hand the hand that held the tool
     */
    public static void reportBroken(Player player, ItemStack original, InteractionHand hand) {}

    /**
     * Does nothing: Fabric has no item-destroyed event to post.
     *
     * @param player the player who used up the stack
     * @param original a copy of the stack before it was used up
     * @param hand the hand that held the stack
     */
    public static void reportConsumed(Player player, ItemStack original, InteractionHand hand) {}
}

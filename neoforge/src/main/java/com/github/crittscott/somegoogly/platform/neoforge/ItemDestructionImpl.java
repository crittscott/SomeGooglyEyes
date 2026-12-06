package com.github.crittscott.somegoogly.platform.neoforge;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.EventHooks;

/** NeoForge implementation of the emptied-item reports, through the item-destroyed event. */
public final class ItemDestructionImpl {

    private ItemDestructionImpl() {}

    /**
     * {@code player} broke the tool {@code original}, a copy of the stack, in {@code hand} by
     * wearing it out.
     *
     * @param player the player whose tool broke
     * @param original a copy of the stack before it broke
     * @param hand the hand that held the tool
     */
    public static void reportBroken(Player player, ItemStack original, InteractionHand hand) {
        EventHooks.onPlayerDestroyItem(player, original, hand);
    }

    /**
     * {@code player} used up the last of {@code original}, a copy of the stack, in {@code hand}.
     *
     * @param player the player who used up the stack
     * @param original a copy of the stack before it was used up
     * @param hand the hand that held the stack
     */
    public static void reportConsumed(Player player, ItemStack original, InteractionHand hand) {
        EventHooks.onPlayerDestroyItem(player, original, hand);
    }
}

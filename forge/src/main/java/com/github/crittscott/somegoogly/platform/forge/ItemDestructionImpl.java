package com.github.crittscott.somegoogly.platform.forge;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ForgeEventFactory;

/** Forge implementation of the emptied-item reports, through the item-destroyed event. */
public final class ItemDestructionImpl {

    private ItemDestructionImpl() {}

    /**
     * Forge calls its item-destroyed event from the interaction code, not from {@code
     * hurtAndBreak}, so report here.
     *
     * @param player the player whose tool broke
     * @param original a copy of the stack before it broke
     * @param hand the hand that held the tool
     */
    public static void reportBroken(Player player, ItemStack original, InteractionHand hand) {
        ForgeEventFactory.onPlayerDestroyItem(player, original, hand);
    }

    /**
     * Posts Forge's item-destroyed event for the used-up stack.
     *
     * @param player the player who used up the stack
     * @param original a copy of the stack before it was used up
     * @param hand the hand that held the stack
     */
    public static void reportConsumed(Player player, ItemStack original, InteractionHand hand) {
        ForgeEventFactory.onPlayerDestroyItem(player, original, hand);
    }
}

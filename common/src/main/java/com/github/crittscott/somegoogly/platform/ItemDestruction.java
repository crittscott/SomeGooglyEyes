package com.github.crittscott.somegoogly.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Reports a player's item that a use emptied, for uses that end the click outside the vanilla code
 * that reports it. A used-up stack and a broken tool are reported separately because the loaders
 * differ on the second: Forge fires its item-destroyed event from {@code hurtAndBreak} itself,
 * NeoForge does not, and Fabric has no such event.
 */
public final class ItemDestruction {

    private ItemDestruction() {}

    /**
     * {@code player} broke the tool {@code original}, a copy of the stack, in {@code hand} by
     * wearing it out.
     *
     * @param player the player whose tool broke
     * @param original a copy of the stack before it broke
     * @param hand the hand that held the tool
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static void reportBroken(Player player, ItemStack original, InteractionHand hand) {
        throw new AssertionError();
    }

    /**
     * {@code player} used up the last of {@code original}, a copy of the stack, in {@code hand}.
     *
     * @param player the player who used up the stack
     * @param original a copy of the stack before it was used up
     * @param hand the hand that held the stack
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static void reportConsumed(Player player, ItemStack original, InteractionHand hand) {
        throw new AssertionError();
    }
}

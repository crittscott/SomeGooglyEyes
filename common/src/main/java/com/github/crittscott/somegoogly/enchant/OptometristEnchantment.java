package com.github.crittscott.somegoogly.enchant;

import com.github.crittscott.somegoogly.registry.ModContent;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * "Optometrist" — a shears-only enchantment that enables non-lethal eye harvesting: right-clicking
 * an eyed mob with optometrist shears pulls its googly eyes off without harming it (see {@code
 * EyeItemService}). Without it, plain shears can only collect eyes by killing the mob.
 *
 * <p>Treasure-only (so it never appears in the enchanting table) but left discoverable and
 * tradeable, matching the vanilla Mending/Frost-Walker pattern: it shows up in loot-chest / fishing
 * enchanted books and librarian trades without needing any loot-table or trade datapack edits.
 *
 * <p>The closest closed vanilla category is {@link EnchantmentCategory#BREAKABLE}; {@link
 * #canEnchant(ItemStack)} narrows that category to shears on both loaders, and {@link #canRollOn}
 * narrows loot's enchant-by-level roll the same way.
 */
public class OptometristEnchantment extends Enchantment {

    /** Creates the rare, two-hand enchantment. */
    public OptometristEnchantment() {
        super(
                Rarity.RARE,
                EnchantmentCategory.BREAKABLE,
                new EquipmentSlot[] {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.is(ModContent.SHEARS);
    }

    /**
     * Whether loot rolling enchantments by level may put Optometrist on {@code stack}: shears, or a
     * book.
     *
     * @param stack the item being enchanted by loot
     * @return whether Optometrist may be rolled onto it
     */
    public static boolean canRollOn(ItemStack stack) {
        return stack.is(Items.BOOK) || ModContent.OPTOMETRIST.get().canEnchant(stack);
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public int getMinCost(int level) {
        return 15;
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }
}

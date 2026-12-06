package com.github.crittscott.somegoogly.recipe;

import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.github.crittscott.somegoogly.eye.state.EyeColor;
import com.github.crittscott.somegoogly.item.EyeItemProperties;
import com.github.crittscott.somegoogly.registry.ModContent;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Special crafting recipe that edits a harvested/looted googly eye's appearance: exactly one {@code
 * googly_eye} plus exactly one modifier ingredient (see {@link #modify}). There is no recipe that
 * <i>creates</i> an eye — this only transforms one you already have.
 *
 * <p>The output is a copy of the input eye (preserving unrelated stack NBT) with the modifier's
 * delta folded onto its {@link AppearanceOverride}.
 */
public class EyeModifierRecipe extends CustomRecipe {

    /**
     * Creates the recipe as its serializer reads it.
     *
     * @param id the recipe's id
     * @param category the recipe book category
     */
    public EyeModifierRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    /** The eye and its validated modified appearance found in a grid. */
    private record Match(ItemStack eye, AppearanceOverride appearance) {}

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        Match match = find(input);
        if (match == null) {
            return ItemStack.EMPTY;
        }
        // Copy (not a fresh stack) so unrelated NBT on the eye survives the edit.
        ItemStack result = match.eye().copyWithCount(1);
        EyeItemProperties.set(result, match.appearance());
        return result;
    }

    /**
     * {@code current} with the modifier ingredient's change layered on, or {@code null} when {@code
     * stack} is not a modifier: a vanilla dye sets that dye's color on the iris (set, not blended),
     * glowstone dust forces glow on, redstone dust forces it off, and a cobweb strips every
     * override, leaving a bare eye that falls back to config appearance. Geometry stays in config.
     */
    @Nullable
    private static AppearanceOverride modify(AppearanceOverride current, ItemStack stack) {
        if (stack.getItem() instanceof DyeItem dye) {
            return current.withIrisColor(EyeColor.of(dye.getDyeColor().getTextureDiffuseColors()));
        }
        if (stack.is(Items.GLOWSTONE_DUST)) {
            return current.withGlow(true);
        }
        if (stack.is(Items.REDSTONE)) {
            return current.withGlow(false);
        }
        if (stack.is(Items.COBWEB)) {
            return AppearanceOverride.EMPTY;
        }
        return null;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Nullable
    private static Match find(CraftingContainer input) {
        ItemStack eye = ItemStack.EMPTY;
        ItemStack modifierStack = ItemStack.EMPTY;

        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModContent.GOOGLY_EYE.get())) {
                if (!eye.isEmpty()) {
                    return null; // more than one eye
                }
                eye = stack;
                continue;
            }
            if (!modifierStack.isEmpty()) {
                return null; // more than one modifier
            }
            modifierStack = stack;
        }

        if (eye.isEmpty() || modifierStack.isEmpty()) {
            return null;
        }
        AppearanceOverride appearance = modify(EyeItemProperties.get(eye), modifierStack);
        return appearance == null ? null : new Match(eye, appearance);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        // Representative stack for recipe-book display; the real output is computed in assemble().
        return new ItemStack(ModContent.GOOGLY_EYE.get());
    }

    @Override
    public RecipeSerializer<EyeModifierRecipe> getSerializer() {
        return ModContent.EYE_MODIFIER_RECIPE.get();
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return find(input) != null;
    }
}

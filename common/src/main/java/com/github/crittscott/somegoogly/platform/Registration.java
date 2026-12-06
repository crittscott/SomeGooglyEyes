package com.github.crittscott.somegoogly.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registers the mod's content under its namespace the loader's way: Forge through deferred
 * registers, Fabric directly into the vanilla registries. Each method returns the registered
 * value's supplier, which is valid once the loader has run registration.
 */
public final class Registration {

    private Registration() {}

    /**
     * Register a creative tab built from {@code title}, {@code icon}, and {@code displayItems}.
     *
     * @param name the tab's registry path in the mod's namespace
     * @param title the tab's displayed title
     * @param icon supplies the tab's icon stack
     * @param displayItems generates the items the tab lists
     * @return a supplier of the registered tab
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static Supplier<CreativeModeTab> creativeTab(
            String name,
            Component title,
            Supplier<ItemStack> icon,
            CreativeModeTab.DisplayItemsGenerator displayItems) {
        throw new AssertionError();
    }

    /**
     * Register an enchantment.
     *
     * @param <T> the enchantment class
     * @param name the enchantment's registry path in the mod's namespace
     * @param factory creates the enchantment
     * @return a supplier of the registered enchantment
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static <T extends Enchantment> Supplier<T> enchantment(
            String name, Supplier<T> factory) {
        throw new AssertionError();
    }

    /**
     * Register an item; the factory receives fresh item properties.
     *
     * @param <T> the item class
     * @param name the item's registry path in the mod's namespace
     * @param factory creates the item from fresh properties
     * @return a supplier of the registered item
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static <T extends Item> Supplier<T> item(
            String name, Function<Item.Properties, T> factory) {
        throw new AssertionError();
    }

    /**
     * Register a recipe serializer.
     *
     * @param <T> the serializer class
     * @param name the serializer's registry path in the mod's namespace
     * @param factory creates the serializer
     * @return a supplier of the registered serializer
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static <T extends RecipeSerializer<?>> Supplier<T> recipeSerializer(
            String name, Supplier<T> factory) {
        throw new AssertionError();
    }
}

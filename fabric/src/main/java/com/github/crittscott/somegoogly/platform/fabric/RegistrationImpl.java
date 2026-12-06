package com.github.crittscott.somegoogly.platform.fabric;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabric implementation of the shared registration boundary, directly into the vanilla registries.
 */
public final class RegistrationImpl {

    private RegistrationImpl() {}

    /**
     * Register a creative tab directly into the vanilla registry.
     *
     * @param name the tab's registry path in the mod's namespace
     * @param title the tab's displayed title
     * @param icon supplies the tab's icon stack
     * @param displayItems generates the items the tab lists
     * @return a supplier of the registered tab
     */
    public static Supplier<CreativeModeTab> creativeTab(
            String name,
            Component title,
            Supplier<ItemStack> icon,
            CreativeModeTab.DisplayItemsGenerator displayItems) {
        CreativeModeTab value =
                Registry.register(
                        BuiltInRegistries.CREATIVE_MODE_TAB,
                        SomeGooglyCommon.id(name),
                        FabricItemGroup.builder()
                                .title(title)
                                .icon(icon)
                                .displayItems(displayItems)
                                .build());
        return () -> value;
    }

    /**
     * Register a data component type.
     *
     * @param <T> the component's value type
     * @param name the registry name
     * @param factory the factory that creates the value
     * @return a supplier of the registered data component type
     */
    public static <T> Supplier<DataComponentType<T>> dataComponent(
            String name, Supplier<DataComponentType<T>> factory) {
        DataComponentType<T> value =
                Registry.register(
                        BuiltInRegistries.DATA_COMPONENT_TYPE,
                        SomeGooglyCommon.id(name),
                        factory.get());
        return () -> value;
    }

    /**
     * Register an item directly into the vanilla registry, built from fresh item properties.
     *
     * @param <T> the item type
     * @param name the item's registry path in the mod's namespace
     * @param factory creates the item from fresh properties
     * @return a supplier of the registered item
     */
    public static <T extends Item> Supplier<T> item(
            String name, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, SomeGooglyCommon.id(name));
        T value =
                Registry.register(
                        BuiltInRegistries.ITEM,
                        key,
                        factory.apply(new Item.Properties().setId(key)));
        return () -> value;
    }

    /**
     * Register a recipe serializer directly into the vanilla registry.
     *
     * @param <T> the recipe serializer type
     * @param name the serializer's registry path in the mod's namespace
     * @param factory creates the serializer
     * @return a supplier of the registered recipe serializer
     */
    public static <T extends RecipeSerializer<?>> Supplier<T> recipeSerializer(
            String name, Supplier<T> factory) {
        T value =
                Registry.register(
                        BuiltInRegistries.RECIPE_SERIALIZER,
                        SomeGooglyCommon.id(name),
                        factory.get());
        return () -> value;
    }
}

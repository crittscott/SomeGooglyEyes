package com.github.crittscott.somegoogly.platform.forge;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

/** Forge implementation of the shared registration boundary, through deferred registers. */
public final class RegistrationImpl {

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SomeGooglyCommon.MOD_ID);
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, SomeGooglyCommon.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, SomeGooglyCommon.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SomeGooglyCommon.MOD_ID);

    private RegistrationImpl() {}

    /**
     * Attach every deferred register to the mod bus; called once from the mod constructor.
     *
     * @param modBus the mod event bus
     */
    public static void attach(IEventBus modBus) {
        CREATIVE_TABS.register(modBus);
        DATA_COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
    }

    /**
     * Register a creative tab through the mod's deferred register.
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
        return CREATIVE_TABS.register(
                name,
                () ->
                        CreativeModeTab.builder()
                                .title(title)
                                .icon(icon)
                                .displayItems(displayItems)
                                .build());
    }

    /**
     * Register a data component type.
     *
     * @param name the registry name
     * @param factory the factory that creates the value
     * @param <T> the T type
     * @return the data component
     */
    public static <T> Supplier<DataComponentType<T>> dataComponent(
            String name, Supplier<DataComponentType<T>> factory) {
        return DATA_COMPONENTS.register(name, factory);
    }

    /**
     * Register an item through the mod's deferred register, built from fresh item properties.
     *
     * @param name the item's registry path in the mod's namespace
     * @param factory creates the item from fresh properties
     * @param <T> the item type
     * @return a supplier of the registered item
     */
    public static <T extends Item> Supplier<T> item(
            String name, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, SomeGooglyCommon.id(name));
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(key)));
    }

    /**
     * Register a recipe serializer through the mod's deferred register.
     *
     * @param name the serializer's registry path in the mod's namespace
     * @param factory creates the serializer
     * @param <T> the serializer class
     * @return a supplier of the registered serializer
     */
    public static <T extends RecipeSerializer<?>> Supplier<T> recipeSerializer(
            String name, Supplier<T> factory) {
        return RECIPE_SERIALIZERS.register(name, factory);
    }
}

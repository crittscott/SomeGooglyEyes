package com.github.crittscott.somegoogly.item;

import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.github.crittscott.somegoogly.eye.state.EyeColor;
import com.github.crittscott.somegoogly.eye.state.EyeState;
import com.github.crittscott.somegoogly.eye.state.SkullEyeState;
import com.github.crittscott.somegoogly.registry.ModContent;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The component-backed appearance carried by an eye-bearing item. Shared by {@link GooglyEyeItem}
 * and {@link SlimyEyeItem} so the eye's look survives unchanged as it is crafted from one into the
 * other and finally applied to a mob. Item-to-mob transfer is a straight immutable value copy.
 */
public final class EyeItemProperties {

    /**
     * Tint index of the iris layer in {@code models/item/slimy_eye.json} ({@code layer2}); every
     * loader's Slimy Eye color handler keys the iris tint on it. Must match that model file.
     */
    public static final int SLIMY_EYE_IRIS_TINT_INDEX = 2;

    private EyeItemProperties() {}

    /**
     * The Slimy Eye {@code ItemColor} body shared by all three loaders: the stored iris color for
     * the iris layer as opaque ARGB, {@code -1} (no tint) for every other layer.
     *
     * @param stack the Slimy Eye stack
     * @param tintIndex the model layer's tint index
     * @return the ARGB tint, or {@code -1}
     */
    public static int slimyEyeTint(ItemStack stack, int tintIndex) {
        return tintIndex == SLIMY_EYE_IRIS_TINT_INDEX
                ? get(stack).iris().orElse(EyeColor.BLACK).toOpaqueArgb32()
                : -1;
    }

    /**
     * The tooltip lines of a mob head item that carries googly eyes, appended in place: a marker
     * line, then the eyes' appearance. A head without eyes gets none.
     *
     * @param stack the head item
     * @param tooltip the tooltip lines to append to
     */
    public static void appendHeadTooltip(ItemStack stack, List<Component> tooltip) {
        EyeState.Snapshot eyes = SkullEyeState.itemSnapshot(stack);
        if (eyes != null) {
            tooltip.add(
                    Component.translatable("somegoogly.tooltip.head_eyes")
                            .withStyle(ChatFormatting.GRAY));
            appendTooltip(eyes.properties(), tooltip);
        }
    }

    /**
     * The tooltip lines describing {@code stack}'s appearance, appended in place.
     *
     * @param stack the eye item
     * @param tooltip the tooltip lines to append to
     */
    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        appendTooltip(get(stack), tooltip);
    }

    private static void appendTooltip(AppearanceOverride props, List<Component> tooltip) {
        props.iris()
                .ifPresent(color ->
                        tooltip.add(
                                Component.translatable("somegoogly.tooltip.iris", color.toHex())
                                        .withStyle(ChatFormatting.GRAY)));
        props.cornea()
                .ifPresent(color ->
                        tooltip.add(
                                Component.translatable("somegoogly.tooltip.cornea", color.toHex())
                                        .withStyle(ChatFormatting.GRAY)));
        props.glow()
                .ifPresent(glow ->
                        tooltip.add(
                                Component.translatable(
                                                "somegoogly.tooltip.glow",
                                                Component.translatable(
                                                        glow
                                                                ? "somegoogly.value.on"
                                                                : "somegoogly.value.off"))
                                        .withStyle(ChatFormatting.GRAY)));
    }

    /**
     * The stack's appearance override, or {@link AppearanceOverride#EMPTY} when it has none.
     *
     * @param stack the eye item
     * @return its appearance override
     */
    public static AppearanceOverride get(ItemStack stack) {
        return stack.getOrDefault(ModContent.EYE_PROPERTIES.get(), AppearanceOverride.EMPTY);
    }

    /**
     * Store {@code properties} on the stack; an empty override removes the component.
     *
     * @param stack the eye item
     * @param properties the appearance to store
     */
    public static void set(ItemStack stack, AppearanceOverride properties) {
        if (properties.isEmpty()) {
            stack.remove(ModContent.EYE_PROPERTIES.get());
        } else {
            stack.set(ModContent.EYE_PROPERTIES.get(), properties);
        }
    }
}

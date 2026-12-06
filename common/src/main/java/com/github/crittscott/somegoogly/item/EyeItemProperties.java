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
import java.util.function.Consumer;

/**
 * The component-backed appearance carried by an eye-bearing item. Shared by {@link GooglyEyeItem}
 * and {@link SlimyEyeItem} so the eye's look survives unchanged as it is crafted from one into the
 * other and finally applied to a mob. Item-to-mob transfer is a straight immutable value copy.
 */
public final class EyeItemProperties {

    private EyeItemProperties() {}

    /**
     * The Slimy Eye's iris-layer tint: the stored iris color (black when unset) as opaque ARGB.
     *
     * @param stack the Slimy Eye stack
     * @return the opaque ARGB iris tint
     */
    public static int slimyEyeIrisColor(ItemStack stack) {
        return get(stack).iris().orElse(EyeColor.BLACK).toOpaqueArgb32();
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
            appendTooltip(eyes.properties(), tooltip::add);
        }
    }

    /**
     * The tooltip lines describing {@code stack}'s appearance, appended in place.
     *
     * @param stack the stack to describe
     * @param tooltip receives each tooltip line
     */
    public static void appendTooltip(ItemStack stack, Consumer<Component> tooltip) {
        appendTooltip(get(stack), tooltip);
    }

    private static void appendTooltip(AppearanceOverride props, Consumer<Component> tooltip) {
        props.iris()
                .ifPresent(color ->
                        tooltip.accept(
                                Component.translatable("somegoogly.tooltip.iris", color.toHex())
                                        .withStyle(ChatFormatting.GRAY)));
        props.cornea()
                .ifPresent(color ->
                        tooltip.accept(
                                Component.translatable("somegoogly.tooltip.cornea", color.toHex())
                                        .withStyle(ChatFormatting.GRAY)));
        props.glow()
                .ifPresent(glow ->
                        tooltip.accept(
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

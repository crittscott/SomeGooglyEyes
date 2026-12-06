package com.github.crittscott.somegoogly.client.picker;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.picker.PickerGate;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;


import java.util.List;

/**
 * The picker's keybindings, all rebindable in Options → Controls, and the routing of their presses
 * to {@link PickerState} while the picker is active. Driven from each loader's client key-mapping
 * and tick hooks; only the toggle key works when the picker is off.
 *
 * <p>The keyboard is navigation + a live view only: toggle the picker, lock onto a mob, and cycle
 * parts. All eye editing (position, rotation, properties, save/delete, export) is done through the
 * {@code /sg} CLI; the keyboard deliberately doesn't mutate eyes.
 */
public final class PickerInput {

    /** The key mapping category that lists the picker keys. */
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(SomeGooglyCommon.id("picker"));

    /** Choose the mob in view, or release the chosen one. */
    public static final KeyMapping LOCK = key("lock", InputConstants.KEY_V);
    /** Select the chosen mob's next model part. */
    public static final KeyMapping PART_NEXT = key("part_next", InputConstants.KEY_RBRACKET);
    /** Select the chosen mob's previous model part. */
    public static final KeyMapping PART_PREV = key("part_prev", InputConstants.KEY_LBRACKET);
    /** Turn the picker on or off. */
    public static final KeyMapping TOGGLE = key("toggle", InputConstants.KEY_K);

    /**
     * Every picker key, in the order their presses are handled; each loader registers exactly
     * these.
     */
    public static final List<KeyMapping> KEYS =
            List.of(TOGGLE, LOCK, PART_PREV, PART_NEXT); // after the keys it lists

    private PickerInput() {}

    private static void message(String key, Object... args) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendOverlayMessage(Component.translatable(key, args));
        }
    }

    private static KeyMapping key(String name, int key) {
        return new KeyMapping("key.somegoogly." + name, key, CATEGORY);
    }

    /**
     * Drain each picker key's click queue, routing presses to {@link #handle}. Call once per client
     * tick.
     */
    public static void consumePendingKeys() {
        for (KeyMapping key : KEYS) {
            while (key.consumeClick()) {
                handle(key);
            }
        }
    }

    /** Act on one picker key press, unless a screen is open. */
    private static void handle(KeyMapping key) {
        // A queued press is drained here, apart from when it was pressed, so a screen may have
        // opened in between (e.g. chat, to type the /sg CLI); picker actions are ignored while one
        // is open.
        if (Minecraft.getInstance().gui.screen() != null) {
            return;
        }

        if (key == TOGGLE) {
            if (!PickerState.isActive()) {
                // The server refuses picker requests from anyone else, so don't let the picker turn
                // on.
                LocalPlayer player = Minecraft.getInstance().player;
                if (player == null || !PickerGate.mayUsePicker(player)) {
                    message("somegoogly.command.picker.not_authorized");
                    return;
                }
                PickerState.activate();
                message("somegoogly.command.picker.toggle_on", LOCK.getTranslatedKeyMessage());
            } else {
                PickerState.deactivate(); // also releases the frozen mob on exit
                message("somegoogly.command.picker.toggle_off");
            }
            return;
        }
        if (!PickerState.isActive()) {
            return;
        }

        if (key == LOCK) {
            if (PickerState.target() != null) {
                PickerState.unlock();
                message("somegoogly.command.picker.unchose");
            } else {
                message("somegoogly.command.picker.feedback", PickerState.lockOn());
            }
        } else if (key == PART_PREV) {
            PickerState.cyclePart(-1);
        } else if (key == PART_NEXT) {
            PickerState.cyclePart(1);
        }
    }
}

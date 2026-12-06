package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.PresentationEyes;
import com.github.crittscott.somegoogly.eye.behavior.BehaviorSettings;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

/**
 * Test-source facades for driving the production runtime's caches and clocks without a rendered
 * client.
 */
final class TestEyeRuntime {

    private TestEyeRuntime() {}

    /** Drives boat presentations through the client runtime. */
    static final class BoatCache {
        /** Creates the facade, clearing the client runtime. */
        BoatCache() {
            ClientEyeRuntime.clear();
        }

        /** Clears every presentation the client runtime holds. */
        void clear() {
            ClientEyeRuntime.clear();
        }

        /**
         * Finds the presentation the client runtime holds for {@code boat}.
         *
         * @param boat the boat to look up
         * @return the boat's presentation, or {@code null} when it has none
         */
        @Nullable PresentationEyes find(AbstractBoat boat) {
            return ClientEyeRuntime.boatEyes(boat);
        }

        /**
         * Resolve a supported fixture, failing at setup when its presentation is absent.
         * @param boat the boat to look up
         * @return the boat's presentation
         */
        PresentationEyes get(AbstractBoat boat) {
            return Objects.requireNonNull(find(boat), "supported fixture must have a presentation");
        }

        /**
         * Advances the world clock's presentations.
         *
         * @param time the level's game time
         * @param settings the behavior settings in effect
         */
        void tick(long time, BehaviorSettings settings) {
            ClientEyeRuntime.tickWorld(time, settings);
        }
    }

    /** Drives GUI item presentations through the client runtime. */
    static final class GuiCache {
        /** Creates the facade, clearing the client runtime. */
        GuiCache() {
            ClientEyeRuntime.clear();
        }

        /** Clears every presentation the client runtime holds. */
        void clear() {
            ClientEyeRuntime.clear();
        }

        /**
         * Finds the GUI slot's presentation, creating it when the stack supports eyes.
         *
         * @param key the GUI slot that shows the stack
         * @param stack the stack shown in the slot
         * @return the slot's presentation, or {@code null} when it has none
         */
        @Nullable PresentationEyes find(ClientEyeRuntime.GuiKey key, ItemStack stack) {
            return ClientEyeRuntime.guiEyes(key, stack);
        }

        /**
         * Resolve a supported fixture, failing at setup when its presentation is absent.
         * @param stack the stack shown in the slot
         * @param key the GUI slot that shows the stack
         * @return the slot's presentation
         */
        PresentationEyes get(ClientEyeRuntime.GuiKey key, ItemStack stack) {
            return Objects.requireNonNull(
                    find(key, stack), "supported fixture must have a presentation");
        }

        /**
         * Advances the GUI clock's presentations for one frame.
         *
         * @param view the open screen, or {@code null} when none is open
         * @param settings the behavior settings in effect
         */
        void tick(@Nullable Object view, BehaviorSettings settings) {
            ClientEyeRuntime.tickGui(view, settings);
        }
    }

    /** Drives held-item presentations through the client runtime. */
    static final class HandCache {
        /** Creates the facade, clearing the client runtime. */
        HandCache() {
            ClientEyeRuntime.clear();
        }

        /** Clears every presentation the client runtime holds. */
        void clear() {
            ClientEyeRuntime.clear();
        }

                /**
                 * Puts the stack in the holder's hand and finds its presentation.
                 *
                 * @param holder the entity holding the stack
                 * @param hand the hand that holds it
                 * @param stack the held stack
                 * @return the hand's presentation, or {@code null} when it has none
                 */
        @Nullable PresentationEyes find(
                LivingEntity holder, InteractionHand hand, ItemStack stack) {
            holder.setItemInHand(hand, stack);
            return ClientEyeRuntime.handEyes(holder, hand, stack);
        }

        /**
         * Resolve a supported fixture, failing at setup when its presentation is absent.
         * @param hand the hand that holds it
         * @param holder the entity holding the stack
         * @param stack the held stack
         * @return the hand's presentation
         */
        PresentationEyes get(LivingEntity holder, InteractionHand hand, ItemStack stack) {
            return Objects.requireNonNull(
                    find(holder, hand, stack), "supported fixture must have a presentation");
        }

        /**
         * Removes every hand presentation of a holder.
         *
         * @param holder the holder's UUID
         */
        void remove(UUID holder) {
            ClientEyeRuntime.removeHands(holder);
        }

        /**
         * Advances the world clock's presentations when simulating.
         *
         * @param time the level's game time
         * @param simulate whether the client simulates this tick; nothing advances otherwise
         * @param settings the behavior settings in effect
         */
        void tick(long time, boolean simulate, BehaviorSettings settings) {
            if (simulate) {
                ClientEyeRuntime.tickWorld(time, settings);
            }
        }
    }

    /**
     * Build a supported presentation fixture, failing at setup if its layout cannot be created.
     * @param stack the stack whose eyes the presentation shows
     * @param id the presentation's identity
     * @return the new presentation
     */
    static PresentationEyes presentation(UUID id, ItemStack stack) {
        return Objects.requireNonNull(
                PresentationEyes.create(id, stack), "supported presentation fixture must resolve");
    }
}

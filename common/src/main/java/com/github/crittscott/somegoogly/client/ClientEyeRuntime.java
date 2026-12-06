package com.github.crittscott.somegoogly.client;

import com.github.crittscott.somegoogly.config.ClientEyeConfigs;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.eye.BoatEyeLayout;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.behavior.BehaviorSettings;
import com.github.crittscott.somegoogly.eye.behavior.EyeBehavior;
import com.github.crittscott.somegoogly.eye.state.EyeState;
import com.github.crittscott.somegoogly.eye.state.SkullEyeState;
import com.github.crittscott.somegoogly.registry.ModContent;
import com.google.common.collect.MapMaker;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToLongFunction;

import javax.annotation.Nullable;

/**
 * Loader-neutral owner of every client eye simulation and its lifecycle: mobs, boats, placed heads,
 * framed items, items in hands (first and third person), and GUI items. World presentations share
 * one simulation clock that stops while the game is paused; GUI items have their own clock that
 * keeps running. It also owns the one nested draw context that tells an item or head draw which GUI
 * slot, animation, and head it belongs to.
 */
public final class ClientEyeRuntime {

    /** Evict a simulation once it has gone unshown for more than this many of its cache's ticks. */
    private static final int EVICT_IDLE_TICKS = 10;

    /** Simulate only what was shown this tick or last (freezes off-screen eyes). */
    private static final int SIMULATE_IDLE_TICKS = 1;

    private static final long NANOS_PER_TICK = 1_000_000_000L / SharedConstants.TICKS_PER_SECOND;

    /** The view key of items drawn outside any screen: the hotbar and other HUD items. */
    public static final Object HUD = new Object();

    // Anger survives render-tracker eviction but not entity unloading or client world replacement.
    private static final Set<Integer> ANGRY = new HashSet<>();
    private static final Map<LivingEntity, ReceivedBehavior> BEHAVIORS = new HashMap<>();
    private static final Map<Boat, BoatEntry> BOATS = new HashMap<>();

    /** The enclosing draw contexts; the innermost is {@link #current}. */
    private static final Deque<DrawContext> DRAWS = new ArrayDeque<>();

    private static final Map<ItemFrame, PresentationEyes> FRAMES = new HashMap<>();
    private static final Map<GuiKey, GuiEntry> GUI = new HashMap<>();
    // Received hand reactions survive disposable hand simulations, like mob expressions survive
    // trackers.
    private static final Map<HandKey, HandBehavior> HAND_BEHAVIORS = new HashMap<>();
    private static final Map<HandKey, HandEntry> HANDS = new HashMap<>();

    /**
     * Eye layouts of head items drawn without an animation, by the item's eye-state component
     * value. Keys are weak and compared by identity: every change to an item's eyes stores a new
     * value, and a value no stack holds any longer frees its entry.
     */
    private static final Map<EyeState.Snapshot, RestingHead> RESTING_HEADS =
            new MapMaker().weakKeys().makeMap();

    /**
     * Placed heads' eyes by position, under the same render-driven eviction and simulation as mob
     * trackers.
     */
    private static final Map<BlockPos, PresentationEyes> SKULLS = new HashMap<>();

    private static final Map<LivingEntity, GooglyTracker> TRACKERS = new HashMap<>();
    private static int clientTicks;
    private static DrawContext current = DrawContext.NONE;
    private static long guiSeed;
    private static long guiTicks;
    private static long lastGuiTickNanos = System.nanoTime();
    private static long simulationTicks;

    private ClientEyeRuntime() {}

    /** What a {@link GuiKey} identifies an item by. */
    public enum GuiKind {
        /** The item carried on the cursor. */
        CURSOR,
        /** A hotbar slot on the HUD. */
        HOTBAR,
        /** A draw position in the current screen or on the HUD. */
        POSITION,
        /** An inventory or container slot in the current screen. */
        SLOT
    }

    /**
     * One draw scope: the placed head or head item being drawn and its partial tick, the item
     * animation selected for it, and the GUI identity of the slot it is drawn in. A nested scope
     * inherits what it does not set.
     *
     * @param block the head block being drawn, if any
     * @param item the head item being drawn, if any
     * @param partialTick the head block's partial tick
     * @param draw the animation for the item being drawn
     * @param guiKey the GUI identity of the enclosing presentation, if any
     */
    public record DrawContext(
            @Nullable BlockEntity block,
            @Nullable ItemStack item,
            float partialTick,
            PresentationEyes.Draw draw,
            @Nullable GuiKey guiKey) {
        static final DrawContext NONE =
                new DrawContext(null, null, 0F, PresentationEyes.Draw.NONE, null);
    }

    /**
     * Coordinates are used only for generic previews; slots and cursor items use logical indexes.
     *
     * @param view the screen showing the item, or {@link #HUD}
     * @param kind what the remaining fields identify the item by
     * @param x the draw x position, or the slot or hotbar index
     * @param y the draw y position, or zero for an index
     * @param seed the draw's seed, or zero for an index
     */
    public record GuiKey(Object view, GuiKind kind, int x, int y, int seed) {}

    private record HandBehavior(LivingEntity holder, ReceivedBehavior received) {}

    private record HandKey(UUID holder, InteractionHand hand) {}

    /** Entity-lifetime expression timing, independent of any disposable render tracker. */
    record ReceivedBehavior(EyeBehavior behavior, long seed, long startedAt) {}

    /**
     * A resting head item's eyes: its state, the kind of head the layout was resolved for, the
     * layout, and the layout's heads shown on the item.
     *
     * @param snapshot the eye state snapshot
     * @param entity the id of the entity type
     * @param helper the head's eye helper
     * @param parts the parts
     */
    // Cached draw indices are read-only; drawing consumes the array directly, not value equality.
    @SuppressWarnings("ArrayRecordComponent")
    public record RestingHead(
            EyeState.Snapshot snapshot, ResourceLocation entity, HeadInfo helper, int[] parts) {}

    private static final class BoatEntry {
        final String attachment;
        final RuntimeConfig config;
        final PresentationEyes eyes;
        long lastShown;

        BoatEntry(String attachment, RuntimeConfig config, PresentationEyes eyes) {
            this.attachment = attachment;
            this.config = config;
            this.eyes = eyes;
        }

        boolean matches(Boat boat, @Nullable RuntimeConfig current) {
            return config == current && attachment.equals(BoatEyeLayout.attachment(boat));
        }
    }

    private static final class GuiEntry {
        final PresentationEyes eyes;
        long lastShown;

        GuiEntry(PresentationEyes eyes) {
            this.eyes = eyes;
        }
    }

    private static final class HandEntry {
        final PresentationEyes eyes;
        final LivingEntity holder;
        long lastShown;

        HandEntry(PresentationEyes eyes, LivingEntity holder) {
            this.eyes = eyes;
            this.holder = holder;
        }
    }

    /**
     * {@code frame}'s item draw starts, with its eye if the item has one; ended by {@link
     * #endItemDraw}.
     *
     * @param frame the item frame being drawn
     * @param partialTick the frame's partial tick
     */
    public static void beginFrame(ItemFrame frame, float partialTick) {
        PresentationEyes eyes = frameEye(frame);
        beginItemDraw(
                eyes == null
                        ? PresentationEyes.Draw.NONE
                        : new PresentationEyes.Draw(eyes, partialTick));
    }

    /**
     * Called by the GUI's core item method, covering slots, the hotbar, and generic previews.
     *
     * @param stack the item being drawn
     * @param x the draw x position
     * @param y the draw y position
     * @param seed the draw's seed, which tells apart items drawn at the same position
     */
    public static void beginGuiDraw(ItemStack stack, int x, int y, int seed) {
        beginItemDraw(
                PresentationEyes.supports(stack)
                        ? guiDraw(stack, x, y, seed)
                        : PresentationEyes.Draw.NONE);
    }

    /**
     * Slots and carried stacks keep one simulation while their on-screen coordinates change; ended
     * by {@link #endItemDraw}. {@code stack} is the one item the scope draws, or null for a scope
     * over several items (the hotbar); a scope for an item that can have no eyes changes nothing.
     *
     * @param view the screen that draws the items, or {@link #HUD}
     * @param kind what {@code index} identifies the item by
     * @param index the slot or hotbar index, or zero for the cursor
     * @param stack the item the scope draws, or {@code null} for several
     */
    public static void beginGuiPresentation(
            Object view, GuiKind kind, int index, @Nullable ItemStack stack) {
        if (stack != null && !PresentationEyes.supports(stack)) {
            push(current);
            return;
        }
        push(
                new DrawContext(
                        current.block(),
                        current.item(),
                        current.partialTick(),
                        current.draw(),
                        new GuiKey(view, kind, index, 0, 0)));
    }

    /**
     * A placed head's or trophy's draw starts; ended by {@link #endItemDraw}.
     *
     * @param block the head block being drawn
     * @param partialTick the draw's partial tick
     */
    public static void beginHead(BlockEntity block, float partialTick) {
        push(new DrawContext(block, null, partialTick, current.draw(), current.guiKey()));
    }

    /**
     * An item's built-in draw starts. Only a head item opens a scope, since no other item reaches
     * the head eye renderer; other mods' built-in item renderers may end the draw early without
     * {@link #endHeadItem}, so any other item must leave nothing behind.
     *
     * @param stack the item whose built-in draw starts; only a head item opens a draw
     */
    public static void beginHeadItem(ItemStack stack) {
        if (SkullEyeState.entityFor(stack) != null) {
            push(new DrawContext(null, stack, 0F, current.draw(), current.guiKey()));
        }
    }

    /**
     * An item draw starts, animated by {@code draw}; ended by {@link #endItemDraw}.
     *
     * @param draw the animation for the item being drawn
     */
    public static void beginItemDraw(PresentationEyes.Draw draw) {
        push(
                draw == current.draw()
                        ? current
                        : new DrawContext(
                                current.block(),
                                current.item(),
                                current.partialTick(),
                                draw,
                                current.guiKey()));
    }

    /**
     * The current boat layout, rebuilt only when its state, geometry, or definition changes.
     *
     * @param boat the boat being drawn
     * @return the boat's eyes, or {@code null} when it shows none
     */
    @Nullable
    public static PresentationEyes boatEyes(Boat boat) {
        var type = EntityType.getKey(boat.getType());
        if (!mayShow(boat, type)) {
            BOATS.remove(boat);
            return null;
        }
        RuntimeConfig config = ClientEyeConfigs.get(type, false);
        BoatEntry entry = BOATS.get(boat);
        if (entry == null || !entry.matches(boat, config)) {
            if (!BoatEyeLayout.isEligible(boat, config)) {
                BOATS.remove(boat);
                return null;
            }
            var snapshot = EyeState.snapshot(boat);
            HeadInfo helper = BoatEyeLayout.resolve(boat, config, snapshot.variantRoll());
            entry =
                    new BoatEntry(
                            BoatEyeLayout.attachment(boat),
                            config,
                            PresentationEyes.create(boat.getUUID(), type, snapshot, helper));
            BOATS.put(boat, entry);
        }
        entry.lastShown = clientTicks;
        return entry.eyes;
    }

    /** Drop render simulations while retaining entity-lifetime reports. */
    public static void clear() {
        GUI.clear();
        HANDS.clear();
        RESTING_HEADS.clear();
        guiTicks = 0;
        BOATS.clear();
        FRAMES.clear();
        SKULLS.clear();
        TRACKERS.clear();
    }

    /**
     * The world-presentation counter advanced on each unpaused simulation tick.
     *
     * @return the number of simulation ticks so far
     */
    public static int clientTicks() {
        return clientTicks;
    }

    /**
     * The innermost draw scope.
     *
     * @return the current draw context
     */
    public static DrawContext currentDraw() {
        return current;
    }

    /**
     * The head item draw {@link #beginHeadItem} began for {@code stack} ends; it opened nothing for
     * any other item.
     *
     * @param stack the item whose built-in draw ends
     */
    public static void endHeadItem(ItemStack stack) {
        if (current.item() == stack) {
            endItemDraw();
        }
    }

    /** The innermost draw scope is over. */
    public static void endItemDraw() {
        current = DRAWS.pop();
    }

    /**
     * The rendered frame's eye, or none while its item or the global switches disallow animation.
     */
    @Nullable
    private static PresentationEyes frameEye(ItemFrame frame) {
        if (!ClientEyeConfigs.eyesVisible()
                || frame.isRemoved()
                || !PresentationEyes.supports(frame.getItem())) {
            if (!FRAMES.isEmpty()) {
                FRAMES.remove(frame);
            }
            return null;
        }
        PresentationEyes eye = FRAMES.get(frame);
        if (eye == null || !eye.matches(frame.getItem())) {
            eye = PresentationEyes.create(frame.getUUID(), frame.getItem());
            if (eye == null) {
                FRAMES.remove(frame);
                return null;
            }
            FRAMES.put(frame, eye);
        }
        eye.markRendered(clientTicks);
        return eye;
    }

    /**
     * The tracker for this entity's current placement, creating one on first use and replacing any
     * existing tracker whose {@link HeadInfo} no longer matches (the eye array is shaped from it,
     * so a variant or age change cannot reuse the old tracker).
     *
     * @param living the entity being drawn
     * @param helper the entity's current head placement
     * @return the entity's tracker
     */
    public static GooglyTracker get(LivingEntity living, HeadInfo helper) {
        GooglyTracker tracker = TRACKERS.get(living);
        if (tracker == null || !tracker.matches(helper)) {
            tracker =
                    new GooglyTracker(
                            living,
                            helper,
                            ANGRY.contains(living.getId()),
                            ClientEyeConfigs.behaviors());
            TRACKERS.put(living, tracker);
            synchronizeBehavior(living, tracker);
        }
        return tracker;
    }

    /**
     * The animation of a supported item's GUI draw, if eyes are visible. A slot's former simulation
     * stays until idle eviction or the next {@link #tick} with eyes hidden.
     */
    private static PresentationEyes.Draw guiDraw(ItemStack stack, int x, int y, int seed) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !ClientEyeConfigs.eyesVisible()) {
            return PresentationEyes.Draw.NONE;
        }
        Object view = minecraft.screen;
        GuiKey key = current.guiKey();
        if (key == null) {
            key = new GuiKey(view == null ? HUD : view, GuiKind.POSITION, x, y, seed);
        }
        if (key.kind() == GuiKind.HOTBAR) {
            key = new GuiKey(HUD, GuiKind.HOTBAR, seed, 0, 0);
        }
        PresentationEyes eyes = guiEyes(key, stack);
        return eyes == null
                ? PresentationEyes.Draw.NONE
                : new PresentationEyes.Draw(
                        eyes,
                        Mth.clamp(
                                (float) (System.nanoTime() - lastGuiTickNanos) / NANOS_PER_TICK,
                                0F,
                                1F));
    }

    /**
     * The GUI simulation for {@code key}, replacing one built for another item; unsupported items
     * have none.
     *
     * @param key the item's GUI identity
     * @param stack the item being drawn
     * @return the item's eyes, or {@code null} when it has none
     */
    @Nullable
    public static PresentationEyes guiEyes(GuiKey key, ItemStack stack) {
        GuiEntry entry = GUI.get(key);
        if (entry == null || !entry.eyes.matches(stack)) {
            PresentationEyes eyes = PresentationEyes.create(new UUID(0L, ++guiSeed), stack);
            if (eyes == null) {
                GUI.remove(key);
                return null;
            }
            eyes.useGuiGravity();
            entry = new GuiEntry(eyes);
            GUI.put(key, entry);
        }
        entry.lastShown = guiTicks;
        return entry.eyes;
    }

    /**
     * The animation of an item drawn in a hand. Physical left/right display contexts map to logical
     * hands using the holder's dominant arm; first and third person share the hand's simulation. In
     * first person only a loose Googly Eye animates, so a first-person head item stays at rest.
     *
     * @param holder the entity holding the item, or {@code null} when none
     * @param stack the item being drawn
     * @param display where the item is being drawn
     * @return the item's animation, or {@link PresentationEyes.Draw#NONE}
     */
    public static PresentationEyes.Draw handContext(
            @Nullable LivingEntity holder, ItemStack stack, ItemDisplayContext display) {
        boolean firstPerson =
                display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                        || display == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        boolean thirdPerson =
                display == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                        || display == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        if (holder == null
                || (!firstPerson && !thirdPerson)
                || !PresentationEyes.supports(stack)
                || (firstPerson && !stack.is(ModContent.GOOGLY_EYE.get()))) {
            return PresentationEyes.Draw.NONE;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !ClientEyeConfigs.eyesVisible()) {
            return PresentationEyes.Draw.NONE;
        }
        HumanoidArm arm =
                display == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                                || display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                        ? HumanoidArm.LEFT
                        : HumanoidArm.RIGHT;
        InteractionHand hand =
                arm == holder.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        PresentationEyes eyes = handEyes(holder, hand, stack);
        return eyes == null
                ? PresentationEyes.Draw.NONE
                : new PresentationEyes.Draw(
                        eyes, minecraft.getTimer().getGameTimeDeltaPartialTick(false));
    }

    /**
     * The simulation for {@code holder}'s {@code hand}; stack copies and counts keep it, eye
     * changes replace it.
     *
     * @param holder the entity holding the item
     * @param hand the hand that holds it
     * @param stack the held item
     * @return the item's eyes, or {@code null} when it has none
     */
    @Nullable
    public static PresentationEyes handEyes(
            LivingEntity holder, InteractionHand hand, ItemStack stack) {
        HandKey key = new HandKey(holder.getUUID(), hand);
        if (holder.isRemoved()) {
            HANDS.remove(key);
            return null;
        }
        HandEntry entry = HANDS.get(key);
        if (entry == null || entry.holder != holder || !entry.eyes.matches(stack)) {
            PresentationEyes eyes =
                    PresentationEyes.create(
                            BehaviorSettings.handIdentity(holder.getUUID(), hand), stack);
            if (eyes == null) {
                HANDS.remove(key);
                return null;
            }
            entry = new HandEntry(eyes, holder);
            HANDS.put(key, entry);
        }
        entry.lastShown = clientTicks;
        return entry.eyes;
    }

    /**
     * The animation for {@code stack} in the current item draw, if its state still matches.
     *
     * @param stack the item being drawn
     * @return the current animation, or {@link PresentationEyes.Draw#NONE}
     */
    public static PresentationEyes.Draw itemDraw(ItemStack stack) {
        return current.draw().eyes() != null && current.draw().eyes().matches(stack)
                ? current.draw()
                : PresentationEyes.Draw.NONE;
    }

    private static boolean mayShow(Boat boat, ResourceLocation type) {
        return EyeState.hasEyes(boat)
                && !boat.isInvisible()
                && !boat.isRemoved()
                && ClientEyeConfigs.eyesVisible(type);
    }

    /**
     * A boat's eye state arrived from the server; a differing state replaces its simulation.
     *
     * @param boat the boat whose state arrived
     * @param snapshot the boat's new eye state
     */
    // BOATS contains only configured presentations created with a non-null snapshot.
    @SuppressWarnings("NullAway")
    public static void onBoatState(Entity boat, EyeState.Snapshot snapshot) {
        BoatEntry entry = BOATS.get(boat);
        if (entry != null && !entry.eyes.snapshot.equals(snapshot)) {
            BOATS.remove(boat);
        }
    }

    /**
     * Forget a removed entity's simulations, hand reactions, and server-reported anger.
     *
     * @param entity the removed entity
     */
    public static void onEntityRemoved(Entity entity) {
        BOATS.remove(entity);
        removeHands(entity.getUUID());
        HAND_BEHAVIORS.keySet().removeIf(key -> key.holder().equals(entity.getUUID()));
        FRAMES.remove(entity);
        TRACKERS.remove(entity);
        ANGRY.remove(entity.getId());
        BEHAVIORS.remove(entity);
    }

    /** Forget simulations, reports, and anger when the client replaces or unloads its level. */
    public static void onLevelChanged() {
        clear();
        ANGRY.clear();
        BEHAVIORS.clear();
        HAND_BEHAVIORS.clear();
        DRAWS.clear();
        current = DrawContext.NONE;
        simulationTicks = 0;
    }

    /**
     * The live tracker for this entity, or {@code null} if none exists yet (no rebuild on
     * mismatch).
     *
     * @param living the entity to look up
     * @return the entity's tracker, or {@code null}
     */
    @Nullable
    public static GooglyTracker peek(LivingEntity living) {
        return TRACKERS.get(living);
    }

    private static void push(DrawContext context) {
        DRAWS.push(current);
        current = context;
    }

    /**
     * Drop both hands' simulations for {@code holder}.
     *
     * @param holder the holder's UUID
     */
    public static void removeHands(UUID holder) {
        HANDS.keySet().removeIf(key -> key.holder().equals(holder));
    }

    /**
     * The eyes to draw on {@code stack}, a head item of {@code entity}'s kind drawn without an
     * animation, resolved once per eye state; {@code null} when it has none to show.
     *
     * @param stack the head item being drawn
     * @param entity the kind of entity whose head the item is
     * @return the item's decoded eyes, or {@code null}
     */
    @Nullable
    public static RestingHead restingHead(ItemStack stack, ResourceLocation entity) {
        EyeState.Snapshot snapshot = SkullEyeState.itemSnapshot(stack);
        if (snapshot == null) {
            return null;
        }
        RestingHead resting = RESTING_HEADS.get(snapshot);
        // One component value can sit on more than one kind of head item, and the layout depends on
        // the kind.
        if (resting == null || !resting.entity().equals(entity)) {
            HeadInfo helper = ClientEyeConfigs.resolveHead(entity, snapshot.variantRoll());
            resting =
                    new RestingHead(
                            snapshot, entity, helper, SkullEyeState.headParts(entity, helper));
            RESTING_HEADS.put(snapshot, resting);
        }
        return resting.parts().length == 0 ? null : resting;
    }

    /**
     * Record the server-reported anger of {@code living} and pass it to its live tracker, if any.
     *
     * @param living the entity whose anger was reported
     * @param angry whether the entity is angry
     */
    public static void setAngry(LivingEntity living, boolean angry) {
        if (angry) {
            ANGRY.add(living.getId());
        } else {
            ANGRY.remove(living.getId());
        }
        GooglyTracker tracker = TRACKERS.get(living);
        if (tracker != null) {
            tracker.angry = angry;
        }
    }

    /**
     * Retain the latest server expression even before this known entity has rendered.
     *
     * @param living the entity that plays the expression
     * @param behavior the expression
     * @param seed the expression's random seed
     * @param elapsed the ticks the expression had already played when it was sent
     */
    public static void setBehavior(
            LivingEntity living, EyeBehavior behavior, long seed, int elapsed) {
        BEHAVIORS.put(living, new ReceivedBehavior(behavior, seed, simulationTicks - elapsed));
        GooglyTracker tracker = TRACKERS.get(living);
        if (tracker != null) {
            synchronizeBehavior(living, tracker);
        }
    }

    /**
     * Retain the latest server reaction for the loose Googly Eye in {@code holder}'s {@code hand}.
     *
     * @param holder the entity holding the eye
     * @param hand the hand that holds it
     * @param behavior the reaction
     * @param seed the reaction's random seed
     * @param elapsed the ticks the reaction had already played when it was sent
     */
    public static void setHandBehavior(
            LivingEntity holder,
            InteractionHand hand,
            EyeBehavior behavior,
            long seed,
            int elapsed) {
        HAND_BEHAVIORS.put(
                new HandKey(holder.getUUID(), hand),
                new HandBehavior(
                        holder, new ReceivedBehavior(behavior, seed, simulationTicks - elapsed)));
    }

    /**
     * The eyes of the eyed head {@code skull}, a head of {@code entity}'s kind, creating them on
     * first use and replacing any built for another kind of head at the same position or from
     * another state; {@code null} when the client's definitions give it nothing to draw. A load
     * with unchanged state keeps the pupils.
     *
     * @param skull the head block being drawn
     * @param entity the kind of entity whose head it is
     * @return the head's eyes, or {@code null}
     */
    @Nullable
    public static PresentationEyes skullEyes(BlockEntity skull, ResourceLocation entity) {
        PresentationEyes eyes = SKULLS.get(skull.getBlockPos());
        CompoundTag data = SkullEyeState.data(skull);
        if (eyes != null && eyes.headData != data) {
            if (SkullEyeState.snapshot(skull).equals(eyes.snapshot)) {
                eyes.headData = data;
            } else {
                eyes = null;
            }
        }
        if (eyes == null || !entity.equals(eyes.entity)) {
            var snapshot = SkullEyeState.snapshot(skull);
            var layout = ClientEyeConfigs.resolveHead(entity, snapshot.variantRoll());
            int[] parts = SkullEyeState.headParts(entity, layout);
            if (parts.length == 0) {
                SKULLS.remove(skull.getBlockPos());
                return null;
            }
            // Minecraft 1.21.1 deprecates this helper, but it still supplies the stable
            // per-position seed for a placed head's eye simulation in this fixed version.
            @SuppressWarnings("deprecation")
            long seed = Mth.getSeed(skull.getBlockPos());
            eyes = PresentationEyes.placedHead(seed, entity, snapshot, layout, parts);
            eyes.headData = data;
            SKULLS.put(skull.getBlockPos().immutable(), eyes);
        }
        return eyes;
    }

    /**
     * The render-driven lifecycle every eye cache shares, on that cache's own clock: an entry
     * unshown past {@link #EVICT_IDLE_TICKS} or now {@code stale} is removed, and one shown within
     * {@link #SIMULATE_IDLE_TICKS} steps.
     */
    private static <K, V> void sweep(
            Map<K, V> entries,
            long now,
            ToLongFunction<V> lastShown,
            BiPredicate<K, V> stale,
            BiConsumer<K, V> step) {
        Iterator<Map.Entry<K, V>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<K, V> entry = iterator.next();
            long idle = now - lastShown.applyAsLong(entry.getValue());
            if (idle > EVICT_IDLE_TICKS || stale.test(entry.getKey(), entry.getValue())) {
                iterator.remove();
            } else if (idle <= SIMULATE_IDLE_TICKS) {
                step.accept(entry.getKey(), entry.getValue());
            }
        }
    }

    private static void synchronizeBehavior(LivingEntity living, GooglyTracker tracker) {
        ReceivedBehavior received = BEHAVIORS.get(living);
        if (received == null) {
            return;
        }
        long elapsed = simulationTicks - received.startedAt();
        if (elapsed >= received.behavior().defaultDuration()) {
            BEHAVIORS.remove(living);
            tracker.active = null;
            tracker.receivedBehavior = null;
            return;
        }
        if (tracker.receivedBehavior != received) {
            tracker.install(
                    received.behavior(),
                    received.behavior().defaultDuration(),
                    received.seed(),
                    (int) elapsed);
            tracker.receivedBehavior = received;
        } else if (tracker.active != null) {
            tracker.active.age = (int) elapsed;
        }
    }

    /**
     * One client tick: advance the GUI clock and simulate GUI items shown in {@code activeView} (or
     * the HUD), and, when {@code simulate} is true, advance the world clock and simulate the world
     * presentations rendered this tick or last. The client lifecycle disables world simulation
     * while the game is paused. With no level every simulation is dropped; with eyes hidden,
     * simulations and hand reactions are dropped while received expression time still advances.
     *
     * @param level the client's level, or {@code null} when none is loaded
     * @param simulate whether to step world-owned presentations this tick
     * @param activeView the open screen, or {@code null} when none is open
     */
    public static void tick(@Nullable Level level, boolean simulate, @Nullable Object activeView) {
        lastGuiTickNanos = System.nanoTime();
        if (level == null) {
            clear();
            return;
        }
        BehaviorSettings settings = ClientEyeConfigs.behaviors();
        if (!ClientEyeConfigs.eyesVisible()) {
            clear();
            HAND_BEHAVIORS.clear();
        } else {
            tickGui(activeView, settings);
        }
        if (simulate) {
            tickWorld(level.getGameTime(), settings);
        }
    }

    /**
     * Advance received expression time once per unpaused simulation tick, even for unrendered
     * entities.
     */
    private static void tickBehaviors() {
        simulationTicks++;
        BEHAVIORS
                .entrySet()
                .removeIf(entry -> {
                    boolean expired =
                            simulationTicks - entry.getValue().startedAt()
                                    >= entry.getValue().behavior().defaultDuration();
                    if (expired) {
                        GooglyTracker tracker = TRACKERS.get(entry.getKey());
                        if (tracker != null) {
                            tracker.active = null;
                            tracker.receivedBehavior = null;
                        }
                    }
                    return expired;
                });
    }

    /**
     * Advance the GUI clock, even while the world is paused; hidden and departed views do no
     * simulation.
     *
     * @param view the open screen, or {@code null} when none is open; entries for other screens
     *     are dropped
     * @param settings the behavior settings in effect
     */
    public static void tickGui(@Nullable Object view, BehaviorSettings settings) {
        guiTicks++;
        sweep(
                GUI,
                guiTicks,
                entry -> entry.lastShown,
                (key, entry) -> key.view() != HUD && key.view() != view,
                (key, entry) -> entry.eyes.tick(guiTicks, settings));
    }

    /**
     * One unpaused world tick for every world-owned presentation; world time selects ambient
     * expressions.
     *
     * @param gameTime the level's game time
     * @param settings the behavior settings in effect
     */
    public static void tickWorld(long gameTime, BehaviorSettings settings) {
        clientTicks++;
        tickBehaviors();
        HAND_BEHAVIORS
                .entrySet()
                .removeIf(entry -> {
                    HandBehavior report = entry.getValue();
                    return report.holder().isRemoved()
                            || !report.holder()
                                    .getItemInHand(entry.getKey().hand())
                                    .is(ModContent.GOOGLY_EYE.get())
                            || simulationTicks - report.received().startedAt()
                                    >= report.received().behavior().defaultDuration();
                });
        sweep(
                HANDS,
                clientTicks,
                entry -> entry.lastShown,
                (key, entry) ->
                        entry.holder.isRemoved()
                                || !entry.eyes.matches(entry.holder.getItemInHand(key.hand())),
                (key, entry) -> {
                    HandBehavior report = HAND_BEHAVIORS.get(key);
                    if (report != null) {
                        ReceivedBehavior received = report.received();
                        entry.eyes.react(
                                received.behavior(),
                                received.seed(),
                                (int) (simulationTicks - received.startedAt()));
                    }
                    entry.eyes.tick(gameTime, settings, entry.holder);
                });
        sweep(
                BOATS,
                clientTicks,
                entry -> entry.lastShown,
                (boat, entry) ->
                        !mayShow(boat, EntityType.getKey(boat.getType()))
                                || !entry.matches(
                                        boat,
                                        ClientEyeConfigs.get(
                                                EntityType.getKey(boat.getType()), false)),
                (boat, entry) -> entry.eyes.tick(gameTime, settings, boat));
        sweep(
                FRAMES,
                clientTicks,
                eye -> eye.lastRenderTick,
                (frame, eye) -> frame.isRemoved(),
                (frame, eye) -> eye.tick(gameTime, settings));
        sweep(
                SKULLS,
                clientTicks,
                eyes -> eyes.lastRenderTick,
                (pos, eyes) -> false,
                (pos, eyes) -> eyes.tick(gameTime, settings));
        sweep(
                TRACKERS,
                clientTicks,
                tracker -> tracker.lastRenderTick,
                (living, tracker) -> false,
                (living, tracker) -> {
                    synchronizeBehavior(living, tracker);
                    tracker.update(settings);
                });
    }
}

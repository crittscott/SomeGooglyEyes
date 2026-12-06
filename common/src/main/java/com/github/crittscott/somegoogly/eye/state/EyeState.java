package com.github.crittscott.somegoogly.eye.state;

import com.github.crittscott.somegoogly.config.ServerEyeConfigs;
import com.github.crittscott.somegoogly.eye.behavior.ServerBehaviorScheduler;
import com.github.crittscott.somegoogly.network.EyeStatePacket;
import com.github.crittscott.somegoogly.platform.EntityPersistentData;
import com.github.crittscott.somegoogly.platform.Networking;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

/**
 * Persistent, mutable entity eye state — the override layer that sits on top of the shared datapack
 * config ({@link com.github.crittscott.somegoogly.config.EyeConfigModel}).
 *
 * <p>State lives in the mod-owned persistent entity compound and survives entity save/load,
 * dimension changes, aging, mob conversion, and a player leaving the End ({@link #copy}). The
 * loader-specific persistence bridge maps that compound onto each platform's entity storage. Three
 * pieces:
 *
 * <ul>
 *   <li>{@code somegoogly:hasGooglyEyes} — the on/off flag, rolled at spawn and mutable mid-life
 *       (shears remove, slimy eye adds).
 *   <li>{@code somegoogly:eyeVariantRoll} — the 0..1 roll that selects the mob's placement variant,
 *       assigned at first join and redrawn by a slimy-eye application.
 *   <li>{@code somegoogly:eyeOverrides} — an optional compound of per-mob appearance overrides
 *       (iris/cornea tint, glow), applied to all of the mob's eyes.
 * </ul>
 *
 * <p>The read helpers and {@link Snapshot} are side-safe. Server mutation methods write a complete
 * coherent transition and then broadcast one snapshot to the entity's trackers (and the entity
 * itself when it is a player); {@link #sendTo} brings one new tracker up to date. Packet handling
 * installs a snapshot without sending it back to the server.
 */
public final class EyeState {

    /** NBT key of the appearance-override compound. */
    // Persisted NBT keys, so the namespace is written out rather than composed from
    // SomeGooglyCommon.MOD_ID.
    public static final String EYE_OVERRIDES = "somegoogly:eyeOverrides";
    /** NBT key of the has-eyes flag. */
    public static final String HAS_EYES = "somegoogly:hasGooglyEyes";
    /** NBT key of the placement-variant roll. */
    public static final String VARIANT_ROLL = "somegoogly:eyeVariantRoll";

    private EyeState() {}

    /**
     * The full portable eye state of one supported entity or placed mob head, and its one NBT form:
     * the three keys above in a mod-owned compound. A head item carries it as a data component
     * instead, through {@link #CODEC} and {@link #STREAM_CODEC}.
     *
     * @param hasEyes whether the mob has eyes
     * @param variantRoll the variant roll
     * @param properties the eye appearance
     */
    public record Snapshot(boolean hasEyes, float variantRoll, AppearanceOverride properties) {

        public static final Codec<Snapshot> CODEC =
                RecordCodecBuilder.create(instance ->
                        instance.group(
                                        Codec.BOOL.fieldOf("has_eyes").forGetter(Snapshot::hasEyes),
                                        Codec.floatRange(0.0F, 1.0F)
                                                .fieldOf("variant_roll")
                                                .forGetter(Snapshot::variantRoll),
                                        AppearanceOverride.CODEC
                                                .optionalFieldOf(
                                                        "properties", AppearanceOverride.EMPTY)
                                                .forGetter(Snapshot::properties))
                                .apply(instance, Snapshot::new));

        /**
         * No eyes, the first variant, no appearance overrides; what an absent compound reads as.
         */
        public static final Snapshot NONE = new Snapshot(false, 0.0F, AppearanceOverride.EMPTY);

        /** A roll outside 0..1 fails the decode, as it does in {@link #CODEC}. */
        public static final StreamCodec<ByteBuf, Snapshot> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL,
                        Snapshot::hasEyes,
                        ByteBufCodecs.FLOAT.map(EyeState::decodedRoll, roll -> roll),
                        Snapshot::variantRoll,
                        AppearanceOverride.STREAM_CODEC,
                        Snapshot::properties,
                        Snapshot::new);

        /**
         * Read the state keys of {@code data}; absent keys read as {@link #NONE}'s values.
         *
         * @param data the compound to read
         * @return the snapshot
         */
        public static Snapshot read(CompoundTag data) {
            return new Snapshot(
                    data.getBoolean(HAS_EYES),
                    EyeState.variantRoll(data),
                    AppearanceOverride.fromNbt(overridesTag(data)));
        }

        /**
         * Write every state key into {@code data}, removing the overrides compound when there are
         * none and the placement roll when there are no eyes to place.
         *
         * @param data the compound to write into
         */
        public void write(CompoundTag data) {
            data.putBoolean(HAS_EYES, hasEyes);
            if (hasEyes) {
                data.putFloat(VARIANT_ROLL, variantRoll);
            } else {
                data.remove(VARIANT_ROLL);
            }
            writeProperties(data, properties);
        }
    }

    /**
     * Install a synchronized snapshot on the client without broadcasting it.
     *
     * @param entity the entity the snapshot belongs to
     * @param snapshot the received state
     */
    public static void applySnapshot(Entity entity, Snapshot snapshot) {
        snapshot.write(EntityPersistentData.get(entity));
    }

    /** {@code roll} clamped into 0..1, with a non-finite value read as 0. */
    private static float clampRoll(float roll) {
        return Float.isFinite(roll) ? Mth.clamp(roll, 0.0F, 1.0F) : 0.0F;
    }

    /**
     * Drop both tint overrides so the mob's eyes fall back to their config colors; broadcasts.
     *
     * @param entity the entity to update
     */
    public static void clearTints(Entity entity) {
        AppearanceOverride properties = readProperties(entity);
        setProperties(entity, properties.withIrisColor(null).withCorneaColor(null));
    }

    /**
     * Carry the whole eye state from an entity Minecraft is replacing to its replacement (a mob
     * conversion, or a player leaving the End), so the replacement keeps its eyes instead of
     * rolling fresh. Copying before or after the replacement joins its level both work: an
     * initialized target is never re-rolled, and the broadcast reaches whoever already tracks it. A
     * source that never had a chance at eyes (eyeless, no appearance, and a type with no usable
     * definition, such as a tadpole growing into a frog) has no decision worth carrying, so the
     * target keeps its own spawn roll.
     *
     * @param source the entity being replaced
     * @param target its replacement
     */
    public static void copy(LivingEntity source, LivingEntity target) {
        if (!isInitialized(source)
                || (isDefaultState(source) && !ServerEyeConfigs.canEverWearEyes(source))) {
            return;
        }
        snapshot(source).write(EntityPersistentData.get(target));
        sync(target);
    }

    /**
     * {@code roll} as received from the wire; a non-finite value or one outside 0..1 fails the
     * decode.
     */
    private static float decodedRoll(float roll) {
        if (!(roll >= 0.0F && roll <= 1.0F)) {
            throw new DecoderException("Invalid eye placement variant roll " + roll);
        }
        return roll;
    }

    /**
     * Disable eyes and clear their entity-wide appearance with one synchronization.
     *
     * @param entity the entity to update
     */
    public static void disableAndClearProperties(Entity entity) {
        CompoundTag data = EntityPersistentData.get(entity);
        data.putBoolean(HAS_EYES, false);
        writeProperties(data, AppearanceOverride.EMPTY);
        sync(entity);
    }

    /** A fresh placement roll for {@code entity}, drawn from its own random source. */
    private static float drawRoll(Entity entity) {
        return (entity instanceof LivingEntity living ? living.getRandom() : entity.level().random)
                .nextFloat();
    }

    /**
     * Apply a portable appearance, reroll placement, and enable eyes with one synchronization.
     *
     * @param entity the entity to update
     * @param properties the appearance to apply
     */
    public static void enableWithProperties(Entity entity, AppearanceOverride properties) {
        CompoundTag data = EntityPersistentData.get(entity);
        data.putFloat(VARIANT_ROLL, drawRoll(entity));
        writeProperties(data, properties);
        data.putBoolean(HAS_EYES, true);
        sync(entity);
    }

    /**
     * The mob's stored placement-variant roll (0..1), drawn when its eyes first turn on (at first
     * join, or by an admin toggle) and redrawn when a slimy-eye application turns eyes on; an
     * eyeless mob stores none. Maps onto the current age config's weighted variants. Defaults to 0
     * (the first variant) when unset. A stored value outside 0..1 (an edited save) reads clamped
     * into range, and a non-finite one as 0.
     *
     * @param entity the entity to read
     * @return the roll, 0..1
     */
    public static float getVariantRoll(Entity entity) {
        CompoundTag data = EntityPersistentData.find(entity);
        return data == null ? Snapshot.NONE.variantRoll() : variantRoll(data);
    }

    /**
     * Whether the entity currently has eyes; {@code false} when the flag has never been set.
     *
     * @param entity the entity to check
     * @return whether it has eyes
     */
    public static boolean hasEyes(Entity entity) {
        CompoundTag data = EntityPersistentData.find(entity);
        return data != null && data.getBoolean(HAS_EYES);
    }

    /**
     * Store the one-time natural-eye decision, with {@code variantRoll} only when it turned eyes
     * on: most entities never get eyes, and every one of them would otherwise carry an unused roll
     * in the save. Broadcasts to current trackers only when eyes turned on, since an eyeless entity
     * already matches every client's default; later trackers get the state from the start-tracking
     * sync.
     *
     * @param entity the entity to initialize
     * @param hasEyes whether it gets eyes
     * @param variantRoll its placement roll, stored only when it gets eyes
     */
    public static void initialize(Entity entity, boolean hasEyes, float variantRoll) {
        CompoundTag data = EntityPersistentData.get(entity);
        data.putBoolean(HAS_EYES, hasEyes);
        if (hasEyes) {
            data.putFloat(VARIANT_ROLL, variantRoll);
            sync(entity);
        }
    }

    /**
     * Whether this entity's state matches what a freshly created client entity already assumes: no
     * eyes and no appearance overrides. The start-tracking and spawn-time syncs skip the packet in
     * this case; a mid-life mutation always sends, because the client may then hold a snapshot that
     * has to be transitioned back to the default.
     *
     * @param entity the entity to check
     * @return whether it holds the default state
     */
    public static boolean isDefaultState(Entity entity) {
        return !hasEyes(entity) && readProperties(entity).isEmpty();
    }

    /**
     * Whether the server has made this entity's one-time natural-eye decision.
     *
     * @param entity the entity to check
     * @return whether the decision is stored
     */
    public static boolean isInitialized(Entity entity) {
        CompoundTag data = EntityPersistentData.find(entity);
        return data != null && data.contains(HAS_EYES);
    }

    @Nullable
    private static CompoundTag overridesTag(CompoundTag data) {
        return data.contains(EYE_OVERRIDES, Tag.TAG_COMPOUND)
                ? data.getCompound(EYE_OVERRIDES)
                : null;
    }

    private static EyeStatePacket packet(Entity entity) {
        return new EyeStatePacket(entity.getId(), snapshot(entity));
    }

    /**
     * Read the mob's appearance override as {@link AppearanceOverride} ({@link
     * AppearanceOverride#EMPTY} when none). The override compound is the same {@link
     * AppearanceOverride#toNbt} schema an eye item carries, so item↔mob transfer is a straight
     * property copy.
     *
     * @param entity the entity to read
     * @return its appearance override
     */
    public static AppearanceOverride readProperties(Entity entity) {
        CompoundTag data = EntityPersistentData.find(entity);
        return AppearanceOverride.fromNbt(data == null ? null : overridesTag(data));
    }

    /**
     * Send one newly tracking player the entity's snapshot, unless it equals the client default
     * ({@link #isDefaultState}).
     *
     * @param entity the tracked entity
     * @param player the player now tracking it
     */
    public static void sendTo(Entity entity, ServerPlayer player) {
        if (!isDefaultState(entity)) {
            Networking.sendToPlayer(player, packet(entity));
        }
    }

    /**
     * Override the cornea color for every one of the mob's eyes; broadcasts.
     *
     * @param entity the entity to update
     * @param color the cornea color
     */
    public static void setCorneaTint(Entity entity, EyeColor color) {
        setProperties(entity, readProperties(entity).withCorneaColor(color));
    }

    /**
     * {@code null} clears the override (eyes fall back to per-eye config glow).
     *
     * @param entity the entity to update
     * @param glow the glow override, or {@code null}
     */
    public static void setGlow(Entity entity, @Nullable Boolean glow) {
        setProperties(entity, readProperties(entity).withGlow(glow));
    }

    /**
     * Flip the on/off flag and broadcast, leaving the appearance overrides and any stored variant
     * roll untouched; turning eyes on for an entity that never had a roll draws one.
     *
     * @param entity the entity to update
     * @param hasEyes whether it has eyes
     */
    public static void setHasEyes(Entity entity, boolean hasEyes) {
        CompoundTag data = EntityPersistentData.get(entity);
        data.putBoolean(HAS_EYES, hasEyes);
        if (hasEyes && !data.contains(VARIANT_ROLL)) {
            data.putFloat(VARIANT_ROLL, drawRoll(entity));
        }
        sync(entity);
    }

    /**
     * Override the iris color for every one of the mob's eyes; broadcasts.
     *
     * @param entity the entity to update
     * @param color the iris color
     */
    public static void setIrisTint(Entity entity, EyeColor color) {
        setProperties(entity, readProperties(entity).withIrisColor(color));
    }

    /**
     * Replace the mob's whole appearance override (used by the slimy eye and harvest). Writes the
     * {@link AppearanceOverride} as the {@code somegoogly:eyeOverrides} compound and broadcasts.
     *
     * @param entity the entity to update
     * @param properties the new appearance override
     */
    public static void setProperties(Entity entity, AppearanceOverride properties) {
        writeProperties(EntityPersistentData.get(entity), properties);
        sync(entity);
    }

    /**
     * Read all synchronized fields as one coherent value.
     *
     * @param entity the entity to read
     * @return its snapshot
     */
    public static Snapshot snapshot(Entity entity) {
        return Snapshot.read(EntityPersistentData.get(entity));
    }

    /**
     * Tell the scheduler whether a living entity has eyes, then send every viewer the state; every
     * write ends here.
     */
    private static void sync(Entity entity) {
        if (entity instanceof LivingEntity living) {
            if (hasEyes(living)) {
                ServerBehaviorScheduler.onEyesGained(living);
            } else {
                ServerBehaviorScheduler.onEyesLost(living);
            }
        }
        Networking.sendTrackingAndSelf(entity, packet(entity));
    }

    /** The stored roll of {@code data}, clamped ({@link #clampRoll}). */
    private static float variantRoll(CompoundTag data) {
        return clampRoll(data.getFloat(VARIANT_ROLL));
    }

    private static void writeProperties(CompoundTag data, AppearanceOverride properties) {
        if (properties.isEmpty()) {
            data.remove(EYE_OVERRIDES);
        } else {
            data.put(EYE_OVERRIDES, properties.toNbt());
        }
    }
}

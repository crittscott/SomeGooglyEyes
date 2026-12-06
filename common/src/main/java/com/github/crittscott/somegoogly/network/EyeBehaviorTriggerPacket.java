package com.github.crittscott.somegoogly.network;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.eye.behavior.EyeBehavior;

import io.netty.handler.codec.DecoderException;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;

import javax.annotation.Nullable;

/**
 * Server-to-client transient expression on an entity's applied eyes or one specified held hand.
 * Each scope carries its behavior, seed, and elapsed time; newly tracking viewers receive the
 * active expression at its current age. Clients retain the report independently of disposable
 * render simulations.
 */
public record EyeBehaviorTriggerPacket(
        int entityId, Target target, EyeBehavior behavior, long seed, int elapsed)
        implements Payload {

    /** The payload's channel id. */
    public static final ResourceLocation ID = SomeGooglyCommon.id("eye_behavior");

    /** Which eyes the expression plays on. */
    public enum Target {
        /** The entity's applied eyes. */
        ENTITY(0),
        /** The eye held in the main hand. */
        MAIN_HAND(1),
        /** The eye held in the offhand. */
        OFF_HAND(2);
        private final int wireId;

        Target(int wireId) {
            this.wireId = wireId;
        }

        /**
         * Look up a target by its wire number.
         *
         * @param wireId the number read from the packet
         * @return the target, or {@code null} for an unknown number
         */
        @Nullable
        public static Target byWireId(int wireId) {
            for (Target target : values()) if (target.wireId == wireId) return target;
            return null;
        }

        /**
         * The target for an eye held in {@code hand}.
         *
         * @param hand the holding hand
         * @return that hand's target
         */
        public static Target forHand(InteractionHand hand) {
            return hand == InteractionHand.MAIN_HAND ? MAIN_HAND : OFF_HAND;
        }

        /**
         * The hand this target names; {@link #ENTITY} reads as the offhand.
         *
         * @return the hand
         */
        public InteractionHand hand() {
            return this == MAIN_HAND ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        }
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    /**
     * Decode and validate a received payload.
     *
     * @param buffer the buffer to read from
     * @return the decoded packet
     */
    public static EyeBehaviorTriggerPacket read(FriendlyByteBuf buffer) {
        int entityId = buffer.readVarInt();
        Target target = Target.byWireId(buffer.readVarInt());
        if (target == null) throw new DecoderException("Unknown eye behavior target");
        EyeBehavior behavior = EyeBehavior.byWireId(buffer.readVarInt());
        if (behavior == null) {
            throw new DecoderException("Unknown eye behavior");
        }
        if (target != Target.ENTITY
                && behavior != EyeBehavior.GROW
                && behavior != EyeBehavior.SWIRL) {
            throw new DecoderException("Invalid held eye reaction");
        }
        long seed = buffer.readLong();
        int elapsed = buffer.readVarInt();
        if (elapsed < 0 || elapsed > behavior.defaultDuration()) {
            throw new DecoderException("Invalid eye behavior timing");
        }
        return new EyeBehaviorTriggerPacket(entityId, target, behavior, seed, elapsed);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeVarInt(target.wireId);
        buffer.writeVarInt(behavior.wireId());
        buffer.writeLong(seed);
        buffer.writeVarInt(elapsed);
    }
}

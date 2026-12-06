package com.github.crittscott.somegoogly.network;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.github.crittscott.somegoogly.eye.state.EyeState;

import io.netty.handler.codec.DecoderException;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Server → client sync of a single entity's full eye state: the {@code hasGooglyEyes} flag, the
 * chosen placement-variant roll, plus the optional per-mob appearance overrides (see {@link
 * EyeState}). Sent on start-tracking (so a newly watching player gets current state) and whenever
 * the state is mutated mid-life (so changes from shears, a Slimy Eye, or {@code /sg admin} appear
 * immediately on every tracking client). Both paths follow the entity's own spawn on the same
 * connection, so the client always knows the entity id.
 */
public record EyeStatePacket(int entityId, EyeState.Snapshot snapshot) implements Payload {

    /** The payload's channel id. */
    public static final ResourceLocation ID = SomeGooglyCommon.id("eye_state");

    /**
     * Decode and validate a received payload.
     *
     * @param buffer the buffer to read from
     * @return the decoded packet
     */
    public static EyeStatePacket read(FriendlyByteBuf buffer) {
        int entityId = buffer.readVarInt();
        boolean hasGooglyEyes = buffer.readBoolean();
        float variantRoll = buffer.readFloat();
        if (!validRoll(variantRoll)) {
            throw new DecoderException("Invalid eye placement variant roll");
        }
        AppearanceOverride overrides = AppearanceOverride.read(buffer);
        return new EyeStatePacket(
                entityId, new EyeState.Snapshot(hasGooglyEyes, variantRoll, overrides));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeBoolean(snapshot.hasEyes());
        buffer.writeFloat(snapshot.variantRoll());
        snapshot.properties().write(buffer);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    private static boolean validRoll(float variantRoll) {
        return Float.isFinite(variantRoll) && variantRoll >= 0.0F && variantRoll <= 1.0F;
    }
}

package com.github.crittscott.somegoogly.network;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.picker.PickerFreezeService;
import com.github.crittscott.somegoogly.picker.PickerGate;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

import javax.annotation.Nullable;

/**
 * Client → server: "freeze the mob I'm editing" (or release it). The freeze itself — NoAi capture,
 * restore, crash-proofing — is owned by {@link PickerFreezeService} on the server, so it works from
 * a remote client and survives that client disappearing; this packet only asks.
 *
 * <p>Freezing requires picker authorization ({@link PickerGate#authorized}). <b>Unfreezing does
 * not</b>: it only releases the sender's own frozen mob, and gating it would strand a mob frozen if
 * the player lost creative or operator status mid-edit.
 */
public class PickerFreezePacket implements Payload {

    /** The payload's channel id. */
    public static final ResourceLocation ID = SomeGooglyCommon.id("picker_freeze");

    private final boolean freeze;
    @Nullable private final UUID mobId; // present iff freeze

    private PickerFreezePacket(boolean freeze, @Nullable UUID mobId) {
        this.freeze = freeze;
        this.mobId = mobId;
    }

    /**
     * A request to freeze the mob with {@code mobId} for the sender's picker.
     *
     * @param mobId the UUID of the mob to freeze
     * @return the request
     */
    public static PickerFreezePacket freeze(UUID mobId) {
        return new PickerFreezePacket(true, mobId);
    }

    /**
     * A request to release the sender's frozen mob.
     *
     * @return the request
     */
    public static PickerFreezePacket unfreeze() {
        return new PickerFreezePacket(false, null);
    }

    /**
     * Decode and validate a received payload.
     *
     * @param buffer the buffer to read from
     * @return the decoded packet
     */
    public static PickerFreezePacket read(FriendlyByteBuf buffer) {
        boolean freeze = buffer.readBoolean();
        return new PickerFreezePacket(freeze, freeze ? buffer.readUUID() : null);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(freeze);
        if (freeze) {
            buffer.writeUUID(mobId);
        }
    }

    /**
     * Freeze the requested mob for an authorized sender, or release the sender's frozen mob.
     *
     * @param packet the received packet
     * @param sender the player who sent it
     */
    // Private factories and read guarantee mobId is present exactly when freeze is true.
    @SuppressWarnings("NullAway")
    public static void handle(PickerFreezePacket packet, ServerPlayer sender) {
        if (packet.freeze) {
            if (!PickerGate.authorized(sender)) {
                return;
            }
            Component error =
                    PickerFreezeService.freeze(
                            sender.serverLevel(),
                            sender.getUUID(),
                            sender.position(),
                            packet.mobId);
            if (error != null) {
                PickerGate.tell(sender, error);
            }
        } else {
            PickerFreezeService.unfreeze(sender.serverLevel().getServer(), sender.getUUID());
        }
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}

package com.github.crittscott.somegoogly.platform.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Fabric clientbound sends; tracking fanout uses vanilla's tracking-and-self broadcast. */
public final class NetworkingImpl {

    private NetworkingImpl() {}

    /**
     * Send a clientbound payload to every player on {@code server}, encoding it once.
     *
     * @param server the server whose players receive the payload
     * @param payload the payload to send
     */
    public static void sendToAll(MinecraftServer server, CustomPacketPayload payload) {
        server.getPlayerList().broadcastAll(ServerPlayNetworking.createClientboundPacket(payload));
    }

    /**
     * Send a clientbound payload to one player.
     *
     * @param player the receiving player
     * @param payload the payload to send
     */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    /**
     * Send a clientbound payload to every player tracking {@code entity} and, when the entity is
     * itself a server player, to that player too.
     *
     * @param entity the entity whose trackers receive the payload
     * @param payload the payload to send
     */
    public static void sendTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
        ((ServerLevel) entity.level())
                .getChunkSource()
                .sendToTrackingPlayersAndSelf(
                        entity, ServerPlayNetworking.createClientboundPacket(payload));
    }
}

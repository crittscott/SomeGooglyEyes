package com.github.crittscott.somegoogly.platform.forge;

import com.github.crittscott.somegoogly.network.forge.ForgeNetworkTransport;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.PacketDistributor;

/** Forge clientbound sends through the mod's payload channel. */
public final class NetworkingImpl {

    private NetworkingImpl() {}

    /**
     * Send a clientbound payload to every player on {@code server}, encoding it once.
     *
     * @param server the server whose players receive the payload
     * @param payload the payload to send
     */
    public static void sendToAll(MinecraftServer server, CustomPacketPayload payload) {
        ForgeNetworkTransport.channel.send(payload, PacketDistributor.ALL.noArg());
    }

    /**
     * Send a clientbound payload to one player.
     *
     * @param player the receiving player
     * @param payload the payload to send
     */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ForgeNetworkTransport.channel.send(payload, PacketDistributor.PLAYER.with(player));
    }

    /**
     * Send a clientbound payload to every player tracking {@code entity} and, when the entity is
     * itself a server player, to that player too.
     *
     * @param entity the entity whose trackers receive the payload
     * @param payload the payload to send
     */
    public static void sendTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
        ForgeNetworkTransport.channel.send(
                payload, PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
    }
}

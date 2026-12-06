package com.github.crittscott.somegoogly.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Loader bridge for native clientbound payload sends. */
public final class Networking {

    private Networking() {}

    /**
     * Send a clientbound payload to every player on {@code server}, encoding it once.
     *
     * @param payload the payload to send
     * @param server the server whose players receive the payload
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static void sendToAll(MinecraftServer server, CustomPacketPayload payload) {
        throw new AssertionError();
    }

    /**
     * Send a clientbound payload to one player.
     *
     * @param player the receiving player
     * @param payload the payload to send
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        throw new AssertionError();
    }

    /**
     * Send a clientbound payload to every player tracking {@code entity} and, when the entity is
     * itself a server player, to that player too.
     *
     * @param entity the entity whose trackers receive the payload
     * @param payload the payload to send
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static void sendTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
        throw new AssertionError();
    }
}

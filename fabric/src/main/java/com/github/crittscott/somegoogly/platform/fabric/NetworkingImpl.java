package com.github.crittscott.somegoogly.platform.fabric;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.network.Payload;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.locale.Language;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Fabric packet types, the login version check, serverbound receivers dispatched by Fabric on the
 * game thread, and clientbound sends; fanout encodes once and sends through vanilla's tracking
 * broadcasts.
 */
public final class NetworkingImpl {

    /**
     * Login-query channel the server asks about before the player joins. A client that answers it
     * has the mod and replies with its network version; one that does not understand it, or runs
     * another version, is refused.
     */
    public static final ResourceLocation HANDSHAKE = SomeGooglyCommon.id("handshake");

    /** Longest network version a client's handshake reply may hold. */
    private static final int MAX_VERSION_LENGTH = 16;

    private static final Map<ResourceLocation, PacketType<FabricPayload>> PACKET_TYPES =
            packetTypes();

    private NetworkingImpl() {}

    /**
     * Fabric's packet contract stays in this loader; the body and its decoder remain shared with
     * Forge.
     */
    public record FabricPayload(Payload body) implements FabricPacket {
        @Override
        public PacketType<FabricPayload> getType() {
            return type(body.id());
        }

        @Override
        public void write(FriendlyByteBuf buffer) {
            body.write(buffer);
        }
    }

    /** A fresh buffer holding {@code payload}'s body. */
    private static FriendlyByteBuf encode(Payload payload) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        payload.write(buffer);
        return buffer;
    }

    private static Map<ResourceLocation, PacketType<FabricPayload>> packetTypes() {
        Map<ResourceLocation, PacketType<FabricPayload>> types = new HashMap<>();
        for (Payload.Clientbound<?> payload : Payload.CLIENTBOUND) {
            types.put(
                    payload.id(),
                    PacketType.create(
                            payload.id(),
                            buffer -> new FabricPayload(payload.reader().apply(buffer))));
        }
        for (Payload.Serverbound<?> payload : Payload.SERVERBOUND) {
            types.put(
                    payload.id(),
                    PacketType.create(
                            payload.id(),
                            buffer -> new FabricPayload(payload.reader().apply(buffer))));
        }
        return Map.copyOf(types);
    }

    /**
     * A refusal that also reads right to a client lacking our language file; Fabric API loads it on
     * the server.
     */
    private static Component refusal(String key, Object... arguments) {
        return Component.translatableWithFallback(
                key, Language.getInstance().getOrDefault(key), arguments);
    }

    /**
     * Register the login check and the serverbound receivers; called once from the mod initializer.
     */
    public static void register() {
        // Refuse a client without this network version before it joins the world.
        ServerLoginConnectionEvents.QUERY_START.register((handler, server, sender, synchronizer) ->
                sender.sendPacket(HANDSHAKE, PacketByteBufs.empty()));
        ServerLoginNetworking.registerGlobalReceiver(
                HANDSHAKE,
                (server, handler, understood, buffer, synchronizer, responseSender) -> {
                    if (!understood) {
                        handler.disconnect(requiredClientMessage());
                        return;
                    }
                    String version = buffer.readUtf(MAX_VERSION_LENGTH);
                    if (!version.equals(Payload.NETWORK_VERSION)) {
                        handler.disconnect(versionMismatchMessage(version));
                    }
                });
        for (Payload.Serverbound<?> payload : Payload.SERVERBOUND) {
            registerServerbound(payload);
        }
    }

    private static <T extends Payload> void registerServerbound(Payload.Serverbound<T> payload) {
        ServerPlayNetworking.registerGlobalReceiver(
                type(payload.id()),
                (packet, player, sender) ->
                        payload.handler().accept(payload.type().cast(packet.body()), player));
    }

    /**
     * The refusal shown to a client without this mod.
     *
     * @return the translated refusal message
     */
    public static Component requiredClientMessage() {
        return refusal("somegoogly.network.required_client");
    }

    /**
     * Send a clientbound payload to every player on {@code server}, encoding it once.
     *
     * @param server the server whose players receive the payload
     * @param payload the payload to send
     */
    public static void sendToAll(MinecraftServer server, Payload payload) {
        // 1.20.1 has no typed createS2CPacket overload; encode once for vanilla's broadcast.
        server.getPlayerList()
                .broadcastAll(ServerPlayNetworking.createS2CPacket(payload.id(), encode(payload)));
    }

    /**
     * Send a clientbound payload to one player.
     *
     * @param player the receiving player
     * @param payload the payload to send
     */
    public static void sendToPlayer(ServerPlayer player, Payload payload) {
        ServerPlayNetworking.send(player, new FabricPayload(payload));
    }

    /**
     * Send a clientbound payload to every player tracking {@code entity}, and to the entity when it
     * is a player.
     *
     * @param entity the entity whose viewers receive the payload
     * @param payload the payload to send
     */
    public static void sendTrackingAndSelf(Entity entity, Payload payload) {
        // Vanilla's tracking broadcast reuses one encoded packet for every viewer, including the
        // entity itself.
        ((ServerChunkCache) entity.level().getChunkSource())
                .broadcastAndSend(
                        entity,
                        ServerPlayNetworking.createS2CPacket(payload.id(), encode(payload)));
    }

    /**
     * The single Fabric type for a shared payload id, used by registration and sends.
     *
     * @param id the shared payload id
     * @return the Fabric packet type registered for {@code id}
     */
    // Registration installs every declared payload ID before any transport uses its type.
    @SuppressWarnings("NullAway")
    public static PacketType<FabricPayload> type(ResourceLocation id) {
        return PACKET_TYPES.get(id);
    }

    /**
     * The refusal shown to a client running network version {@code clientVersion}.
     *
     * @param clientVersion the network version the client reported
     * @return the translated refusal message
     */
    public static Component versionMismatchMessage(String clientVersion) {
        return refusal(
                "somegoogly.network.version_mismatch", Payload.NETWORK_VERSION, clientVersion);
    }
}

package com.github.crittscott.somegoogly.platform.forge;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.network.Payload;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

import javax.annotation.Nullable;

/**
 * Required Forge payload channel and native packet distribution. The channel's version is the
 * network version, and both sides require it, so Forge refuses a client or server without a
 * matching mod.
 */
public final class NetworkingImpl {

    /** The payload channel; each payload's {@code index} in {@link Payload} is its wire id here. */
    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    SomeGooglyCommon.id("network"),
                    () -> Payload.NETWORK_VERSION,
                    Payload.NETWORK_VERSION::equals,
                    Payload.NETWORK_VERSION::equals);

    private NetworkingImpl() {}

    /** Register every payload; called once from the mod constructor, before any send. */
    public static void register() {
        for (Payload.Clientbound<?> payload : Payload.CLIENTBOUND) {
            registerClientbound(payload);
        }
        for (Payload.Serverbound<?> payload : Payload.SERVERBOUND) {
            registerServerbound(payload);
        }
    }

    private static <T extends Payload> void registerClientbound(Payload.Clientbound<T> payload) {
        CHANNEL.messageBuilder(payload.type(), payload.index(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Payload::write)
                .decoder(payload.reader())
                .consumerMainThread((packet, context) -> payload.handler().accept(packet))
                .add();
    }

    private static <T extends Payload> void registerServerbound(Payload.Serverbound<T> payload) {
        CHANNEL.messageBuilder(payload.type(), payload.index(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(Payload::write)
                .decoder(payload.reader())
                .consumerMainThread(
                        (packet, context) -> payload.handler().accept(packet, sender(context)))
                .add();
    }

    @Nullable
    private static ServerPlayer sender(Supplier<NetworkEvent.Context> context) {
        return context.get().getSender();
    }

    /**
     * Send a clientbound payload to every player on the server.
     *
     * @param server the server whose players receive the payload
     * @param payload the payload to send
     */
    public static void sendToAll(MinecraftServer server, Payload payload) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), payload);
    }

    /**
     * Send a clientbound payload to one player.
     *
     * @param player the receiving player
     * @param payload the payload to send
     */
    public static void sendToPlayer(ServerPlayer player, Payload payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    /**
     * Send a clientbound payload to every player tracking {@code entity}, and to the entity when it
     * is a player.
     *
     * @param entity the entity whose viewers receive the payload
     * @param payload the payload to send
     */
    public static void sendTrackingAndSelf(Entity entity, Payload payload) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), payload);
    }
}

package com.github.crittscott.somegoogly.client.platform.forge;

import com.github.crittscott.somegoogly.network.forge.ForgeNetworkTransport;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.PacketDistributor;

/** Forge serverbound sends through the mod's payload channel. */
public final class ClientNetworkingImpl {

    private ClientNetworkingImpl() {}

    /**
     * Send a payload to the server through the loader's networking.
     *
     * @param payload the serverbound payload to send
     */
    public static void sendToServer(CustomPacketPayload payload) {
        ForgeNetworkTransport.channel.send(payload, PacketDistributor.SERVER.noArg());
    }
}

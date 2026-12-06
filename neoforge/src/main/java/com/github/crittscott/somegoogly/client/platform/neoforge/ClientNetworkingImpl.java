package com.github.crittscott.somegoogly.client.platform.neoforge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** NeoForge serverbound sends. */
public final class ClientNetworkingImpl {

    private ClientNetworkingImpl() {}

    /**
     * Send a payload to the server through the loader's networking.
     *
     * @param payload the serverbound payload to send
     */
    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }
}

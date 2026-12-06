package com.github.crittscott.somegoogly.client.platform.fabric;

import com.github.crittscott.somegoogly.network.Payload;
import com.github.crittscott.somegoogly.platform.fabric.NetworkingImpl.FabricPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Fabric serverbound sends. */
public final class ClientNetworkingImpl {

    private ClientNetworkingImpl() {}

    /**
     * Sends {@code payload} to the server through Fabric's play networking.
     *
     * @param payload the serverbound payload to send
     */
    public static void sendToServer(Payload payload) {
        ClientPlayNetworking.send(new FabricPayload(payload));
    }
}

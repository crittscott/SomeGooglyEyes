package com.github.crittscott.somegoogly.client.platform.forge;

import com.github.crittscott.somegoogly.network.Payload;
import com.github.crittscott.somegoogly.platform.forge.NetworkingImpl;

/** Forge serverbound sends through the mod's payload channel. */
public final class ClientNetworkingImpl {

    private ClientNetworkingImpl() {}

    /**
     * Sends {@code payload} to the server through the mod's Forge channel.
     *
     * @param payload the serverbound payload to send
     */
    public static void sendToServer(Payload payload) {
        NetworkingImpl.CHANNEL.sendToServer(payload);
    }
}

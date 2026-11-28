package com.github.crittscott.somegoogly.client.platform.forge;

import com.github.crittscott.somegoogly.network.Payload;
import com.github.crittscott.somegoogly.platform.forge.NetworkingImpl;

/** Forge serverbound sends through the mod's payload channel. */
public final class ClientNetworkingImpl {

    private ClientNetworkingImpl() {}

    public static void sendToServer(Payload payload) {
        NetworkingImpl.CHANNEL.sendToServer(payload);
    }
}

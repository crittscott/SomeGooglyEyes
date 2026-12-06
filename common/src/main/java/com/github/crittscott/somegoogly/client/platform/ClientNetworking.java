package com.github.crittscott.somegoogly.client.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Physical-client loader bridge for native serverbound payload sends. */
public final class ClientNetworking {

    private ClientNetworking() {}

    /**
     * Send a payload to the server through the loader's networking.
     *
     * @param payload the serverbound payload to send
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static void sendToServer(CustomPacketPayload payload) {
        throw new AssertionError();
    }
}

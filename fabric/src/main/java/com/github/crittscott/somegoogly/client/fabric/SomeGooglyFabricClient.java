package com.github.crittscott.somegoogly.client.fabric;

import com.github.crittscott.somegoogly.client.ClientLifecycle;
import com.github.crittscott.somegoogly.client.network.fabric.FabricClientNetworkTransport;
import com.github.crittscott.somegoogly.config.fabric.FabricClientConfig;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

/** Fabric client entry point for configuration, networking, rendering, input, HUD, and commands. */
public final class SomeGooglyFabricClient implements ClientModInitializer {

    /** Creates the Fabric client entry point. */
    public SomeGooglyFabricClient() {}

    @Override
    public void onInitializeClient() {
        FabricClientNetworkTransport.register();
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, context) -> FabricClientCommands.register(dispatcher));
        FabricClientConfig.load();
        FabricClientEvents.register();
        ClientLifecycle.logStartup();
    }
}

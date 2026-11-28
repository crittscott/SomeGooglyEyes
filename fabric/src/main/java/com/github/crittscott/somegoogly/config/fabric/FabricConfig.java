package com.github.crittscott.somegoogly.config.fabric;

import com.github.crittscott.somegoogly.config.ClientConfig;
import com.github.crittscott.somegoogly.config.ServerConfig;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;

/**
 * Fabric TOML storage for the shared {@link ClientConfig} and {@link ServerConfig} runtime values,
 * since Fabric has no config system. The client file loads once at client start. The active world's
 * server file is created and loaded when the server starts and again at the start of each {@code
 * /reload}; its values return to defaults when the server stops. A file missing any key, such as
 * one from an earlier release, is completed with only the absent keys at their defaults; existing
 * values and comments are retained.
 */
public final class FabricConfig {

    /** The per-world directory Forge keeps server configs in, mirrored here. */
    private static final String SERVER_CONFIG_DIR = "serverconfig";

    private FabricConfig() {}

    /**
     * Read {@code config/somegoogly-client.toml}, writing it with defaults if absent, into {@code
     * ClientConfig}.
     */
    public static void loadClient() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(ClientConfig.FILE_NAME);
        if (TomlConfig.load(path, ClientConfig.settings())) {
            ClientConfig.onApplied();
        }
    }

    private static void loadServer(MinecraftServer server) {
        if (loadServer(
                server.getWorldPath(LevelResource.ROOT)
                        .resolve(SERVER_CONFIG_DIR)
                        .resolve(ServerConfig.FILE_NAME))) {
            ServerConfig.onApplied();
        }
    }

    /**
     * Load the server config at {@code path} into {@link ServerConfig}, writing the defaults there
     * if it is absent and adding any keys it lacks. Returns whether it loaded; a failure is logged.
     */
    public static boolean loadServer(Path path) {
        return TomlConfig.load(path, ServerConfig.settings());
    }

    /**
     * Load the server config at server start and each {@code /reload}, and reset it at server stop.
     */
    public static void registerServer() {
        ServerLifecycleEvents.SERVER_STARTING.register(FabricConfig::loadServer);
        // Before the reload's eye-config broadcast, so clients receive the re-read master switch.
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register(
                (server, resources) -> loadServer(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerConfig.resetDefaults());
    }
}

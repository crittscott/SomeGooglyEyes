package com.github.crittscott.somegoogly.config.forge;

import com.github.crittscott.somegoogly.config.ClientConfig;
import com.github.crittscott.somegoogly.config.ConfigValue;
import com.github.crittscott.somegoogly.config.ServerConfig;
import com.github.crittscott.somegoogly.server.ServerServices;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;

/**
 * Forge TOML storage for the shared {@link ClientConfig} and {@link ServerConfig} runtime values:
 * each schema is declared once from the shared settings, registered with Forge, and copied into the
 * shared values whenever Forge loads or reloads its file.
 */
public final class ForgeConfig {

    /** Copies the loaded client file's values into {@link ClientConfig}. */
    private static final Runnable CLIENT_COPY;

    private static final ForgeConfigSpec CLIENT_SPEC;

    /** Copies the loaded server file's values into {@link ServerConfig}. */
    private static final Runnable SERVER_COPY;

    /** Native schema used to load and correct this loader's world server file. */
    public static final ForgeConfigSpec SERVER_SPEC;

    static {
        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        CLIENT_COPY = define(client, ClientConfig.settings());
        CLIENT_SPEC = client.build();
        ForgeConfigSpec.Builder server = new ForgeConfigSpec.Builder();
        SERVER_COPY = define(server, ServerConfig.settings());
        SERVER_SPEC = server.build();
    }

    private ForgeConfig() {}

    private static void applyServerValues() {
        SERVER_COPY.run();
        ServerConfig.onApplied();
    }

    /**
     * Declare {@code settings} on {@code builder}, section by section, returning the step that
     * copies the loaded file's values into them.
     */
    private static Runnable define(ForgeConfigSpec.Builder builder, List<ConfigValue<?>> settings) {
        List<Runnable> copies = new ArrayList<>();
        String section = null;
        for (ConfigValue<?> setting : settings) {
            if (!setting.section().equals(section)) {
                if (section != null) {
                    builder.pop();
                }
                section = setting.section();
                builder.push(section);
            }
            builder.comment(setting.comment().split("\n"));
            if (setting instanceof ConfigValue.Flag flag) {
                ForgeConfigSpec.BooleanValue spec =
                        builder.define(flag.key(), flag.defaultValue().booleanValue());
                copies.add(() -> flag.set(spec.get()));
            } else if (setting instanceof ConfigValue.Ranged ranged) {
                ForgeConfigSpec.IntValue spec =
                        builder.defineInRange(
                                ranged.key(),
                                ranged.defaultValue().intValue(),
                                ranged.min(),
                                ranged.max());
                copies.add(() -> ranged.set(spec.get()));
            } else if (setting instanceof ConfigValue.Parsed<?> list) {
                ForgeConfigSpec.ConfigValue<List<? extends String>> spec =
                        builder.defineList(
                                list.key(),
                                list.defaultValue(),
                                value ->
                                        value instanceof String string
                                                && list.valid().test(string));
                copies.add(() -> list.set(new ArrayList<>(spec.get())));
            }
        }
        builder.pop();
        return () -> copies.forEach(Runnable::run);
    }

    private static void onClientConfigChanged(ModConfigEvent event) {
        if (event instanceof ModConfigEvent.Unloading
                || event.getConfig().getSpec() != CLIENT_SPEC) {
            return;
        }
        CLIENT_COPY.run();
        ClientConfig.onApplied();
    }

    private static void onServerConfigChanged(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SERVER_SPEC) {
            return;
        }
        if (event instanceof ModConfigEvent.Unloading) {
            ServerConfig.resetDefaults();
            return;
        }
        // A reload arrives off the server thread from the file watcher, and can find clients
        // connected, so the whole change is handed to the server thread: no tick sees it half
        // copied.
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (event instanceof ModConfigEvent.Reloading && server != null) {
            server.execute(() -> {
                applyServerValues();
                ServerServices.broadcastEyeSyncIfChanged(server);
            });
        } else {
            applyServerValues();
        }
    }

    /**
     * Register the CLIENT config spec and copy its values into {@link ClientConfig} on load and
     * reload.
     *
     * @param context the mod's Forge loading context, whose mod bus gets the config listener
     */
    // This fixed Minecraft 1.20.1 target retains Forge's context accessor.
    @SuppressWarnings("removal")
    public static void registerClient(FMLJavaModLoadingContext context) {
        ModLoadingContext.get()
                .registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC, ClientConfig.FILE_NAME);
        context.getModEventBus().addListener(ForgeConfig::onClientConfigChanged);
    }

    /**
     * Register the SERVER config spec and copy its values into {@link ServerConfig} on load and
     * reload.
     *
     * @param context the mod's Forge loading context, whose mod bus gets the config listener
     */
    // This fixed Minecraft 1.20.1 target retains Forge's context accessor.
    @SuppressWarnings("removal")
    public static void registerServer(FMLJavaModLoadingContext context) {
        ModLoadingContext.get()
                .registerConfig(ModConfig.Type.SERVER, SERVER_SPEC, ServerConfig.FILE_NAME);
        context.getModEventBus().addListener(ForgeConfig::onServerConfigChanged);
    }
}

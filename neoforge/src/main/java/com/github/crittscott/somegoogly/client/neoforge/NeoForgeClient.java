package com.github.crittscott.somegoogly.client.neoforge;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.ClientLifecycle;
import com.github.crittscott.somegoogly.client.ClientRenderLayers;
import com.github.crittscott.somegoogly.client.SlimyEyeIrisTint;
import com.github.crittscott.somegoogly.client.command.GooglyClientCommands;
import com.github.crittscott.somegoogly.client.compat.GeckoCompat;
import com.github.crittscott.somegoogly.client.picker.PickerHud;
import com.github.crittscott.somegoogly.client.picker.PickerInput;
import com.github.crittscott.somegoogly.client.render.GooglyEyeItemRenderer;
import com.github.crittscott.somegoogly.config.neoforge.NeoForgeClientConfig;
import com.github.crittscott.somegoogly.item.EyeItemProperties;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Physical-client registration for NeoForge client services. */
public final class NeoForgeClient {

    private NeoForgeClient() {}

    // Skin models and entity types come from this event's renderer maps, so each lookup names an
    // installed renderer.
    @SuppressWarnings("NullAway")
    private static void addRendererLayers(EntityRenderersEvent.AddLayers event) {
        ClientRenderLayers.clearCaches();
        for (PlayerModelType skin : event.getSkins()) {
            ClientRenderLayers.install(event.getPlayerRenderer(skin));
            ClientRenderLayers.install(event.getMannequinRenderer(skin));
        }
        for (EntityType<?> entityType : event.getEntityTypes()) {
            ClientRenderLayers.install(event.getRenderer(entityType));
        }
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        ClientLifecycle.tick();
    }

    private static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            ClientEyeRuntime.onEntityRemoved(event.getEntity());
        }
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        EyeItemProperties.appendHeadTooltip(event.getItemStack(), event.getToolTip());
    }

    private static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientEyeRuntime.onLevelChanged();
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientLifecycle.onDisconnect();
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        ClientLifecycle.logStartup();
    }

    /**
     * Register the client config and every client-side NeoForge listener.
     *
     * @param modBus the mod event bus
     * @param gameBus the game event bus
     * @param modContainer the mod container
     */
    public static void register(IEventBus modBus, IEventBus gameBus, ModContainer modContainer) {
        NeoForgeClientConfig.register(modBus, modContainer);

        modBus.addListener(NeoForgeClient::onClientSetup);
        modBus.addListener(NeoForgeClient::addRendererLayers);
        modBus.addListener(NeoForgeClient::registerItemTintSources);
        modBus.addListener(NeoForgeClient::registerSpecialModelRenderers);
        modBus.addListener(NeoForgeClient::registerGuiLayers);
        modBus.addListener(NeoForgeClient::registerKeyMappings);

        gameBus.addListener(NeoForgeClient::registerClientCommands);
        gameBus.addListener(NeoForgeClient::onClientTick);
        gameBus.addListener(NeoForgeClient::onLoggingOut);
        gameBus.addListener(NeoForgeClient::onEntityLeaveLevel);
        gameBus.addListener(NeoForgeClient::onItemTooltip);
        gameBus.addListener(NeoForgeClient::onLevelUnload);
        if (GeckoCompat.isLoaded()) {
            NeoForgeGeckoLayers.register(gameBus);
        }
    }

    private static void registerClientCommands(RegisterClientCommandsEvent event) {
        GooglyClientCommands.register(event.getDispatcher());
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                SomeGooglyCommon.id("picker"),
                (graphics, partialTick) -> PickerHud.render(graphics, graphics.guiWidth()));
    }

    private static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(SlimyEyeIrisTint.ID, SlimyEyeIrisTint.MAP_CODEC);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(PickerInput.CATEGORY);
        PickerInput.KEYS.forEach(event::register);
    }

    private static void registerSpecialModelRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(GooglyEyeItemRenderer.ID, GooglyEyeItemRenderer.Unbaked.MAP_CODEC);
    }
}

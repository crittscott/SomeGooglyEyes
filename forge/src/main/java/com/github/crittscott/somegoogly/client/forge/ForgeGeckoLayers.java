package com.github.crittscott.somegoogly.client.forge;

import com.github.crittscott.somegoogly.client.compat.gecko.GeckoIntegration;

import software.bernie.geckolib.event.GeoRenderEvent;

/**
 * Adds the googly-eye layer to GeckoLib entity renderers; registered only when GeckoLib is present.
 */
final class ForgeGeckoLayers {

    private ForgeGeckoLayers() {}

    static void register() {
        GeoRenderEvent.Entity.CompileRenderLayers.BUS.addListener(ForgeGeckoLayers::compileLayers);
    }

    // GeckoLib's event is raw in its animatable and render-state types; compileLayers builds the
    // layer from the event's own renderer, so the added layer always matches it.
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void compileLayers(GeoRenderEvent.Entity.CompileRenderLayers event) {
        GeckoIntegration.compileLayers(event.getRenderer(), event::addLayer);
    }
}

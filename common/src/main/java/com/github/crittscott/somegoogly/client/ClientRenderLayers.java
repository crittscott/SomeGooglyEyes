package com.github.crittscott.somegoogly.client;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.client.compat.GeckoCompat;
import com.github.crittscott.somegoogly.client.compat.IceAndFireCompat;
import com.github.crittscott.somegoogly.client.render.LayerGooglyEyes;
import com.github.crittscott.somegoogly.client.render.SkullEyeRenderer;
import com.github.crittscott.somegoogly.client.render.resolver.Resolvers;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Installs the vanilla-model eye layer on living renderers after renderer rebuilds, and the eye
 * feature on Ice and Fire CE's legacy mob renderers, which are not living renderers. GeckoLib
 * renderers are not living renderers either; they receive their layer from GeckoLib's own
 * compile-render-layers event.
 */
public final class ClientRenderLayers {

    private static final Set<EntityRenderer<?, ?>> INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static boolean loggedFirstInstall;

    private ClientRenderLayers() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLiving(LivingEntityRenderer renderer) {
        LayerGooglyEyes eyes = new LayerGooglyEyes<>(renderer);
        List<RenderLayer> layers = renderer.layers;
        for (int i = 0; i < layers.size(); i++) {
            if (layers.get(i) instanceof SlimeOuterLayer) {
                layers.add(i, eyes);
                return;
            }
        }
        layers.add(eyes);
    }

    /**
     * Clear the attachment caches once per renderer rebuild; they are keyed by model, so before or
     * after it.
     */
    public static void clearCaches() {
        ClientEyeRuntime.clear();
        Resolvers.clearCaches();
        SkullEyeRenderer.clearCaches();
        GeckoCompat.clearCaches();
    }

    /**
     * Install the eye layer on one renderer: the vanilla-model layer on a living renderer, the Ice
     * and Fire CE feature on its legacy mob renderer; any other renderer is ignored. Duplicate-safe
     * through the weak {@code INSTALLED} set. Client-hidden entities still get the layer; the
     * per-frame render gate hides them, so a config change applies without a renderer rebuild.
     *
     * @param renderer the entity renderer to give the eye layer
     */
    @SuppressWarnings("rawtypes")
    public static void install(EntityRenderer<?, ?> renderer) {
        if (INSTALLED.contains(renderer)) {
            return;
        }
        boolean installed;
        if (renderer instanceof LivingEntityRenderer livingRenderer) {
            addLiving(livingRenderer);
            installed = true;
        } else {
            installed = IceAndFireCompat.install(renderer);
        }
        if (!installed) {
            return;
        }
        INSTALLED.add(renderer);
        if (!loggedFirstInstall) {
            loggedFirstInstall = true;
            SomeGooglyCommon.LOGGER.info("Installing googly-eye layers on entity renderers");
        }
    }
}

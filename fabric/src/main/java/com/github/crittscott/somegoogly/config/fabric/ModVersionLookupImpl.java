package com.github.crittscott.somegoogly.config.fabric;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Optional;

/** Fabric implementation of the loaded-mod version lookup. */
public final class ModVersionLookupImpl {

    private ModVersionLookupImpl() {}

    /**
     * Looks up the friendly version string of the loaded mod {@code modId}.
     *
     * @param modId the mod's id
     * @return the mod's version, or empty if it is not loaded
     */
    public static Optional<String> modVersion(String modId) {
        return FabricLoader.getInstance()
                .getModContainer(modId)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }
}

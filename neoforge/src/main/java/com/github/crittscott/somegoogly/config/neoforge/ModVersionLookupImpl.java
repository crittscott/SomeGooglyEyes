package com.github.crittscott.somegoogly.config.neoforge;

import net.neoforged.fml.ModList;

import java.util.Optional;

/** NeoForge implementation of the loaded-mod version lookup. */
public final class ModVersionLookupImpl {

    private ModVersionLookupImpl() {}

    /**
     * The version of the loaded mod {@code modId}, or empty when it is not loaded.
     *
     * @param modId the mod's id
     * @return the mod's version, or empty if it is not loaded
     */
    public static Optional<String> modVersion(String modId) {
        return ModList.get()
                .getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().toString());
    }
}

package com.github.crittscott.somegoogly.config.forge;

import net.minecraftforge.fml.ModList;

import java.util.Optional;

/** Forge implementation of the loaded-mod version lookup. */
public final class ModVersionLookupImpl {

    private ModVersionLookupImpl() {}

    /**
     * Looks up the version of the loaded mod {@code modId} in Forge's mod list.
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

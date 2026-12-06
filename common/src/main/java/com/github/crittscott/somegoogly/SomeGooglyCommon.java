package com.github.crittscott.somegoogly;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mod identity shared by every platform. Kept separate from the platform-specific mod entry point
 * class so common code never needs to depend on it.
 */
public final class SomeGooglyCommon {
    /** The mod's id and resource namespace. */
    public static final String MOD_ID = "somegoogly";
    /** The mod's display name. */
    public static final String MOD_NAME = "Some Googly Eyes";
    /** The mod's logger. */
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private SomeGooglyCommon() {}

    /**
     * An internal resource identifier in this mod's namespace.
     *
     * @param path the identifier's path
     * @return the identifier {@code somegoogly:path}
     */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

package com.github.crittscott.somegoogly.gametest;

import net.minecraftforge.fml.common.Mod;

/**
 * Stub entry point for the {@code somegoogly_gametest} dev-mod. Loom's gametest source set needs to
 * be registered as a real Forge mod so FML scans it for {@code @GameTestHolder} classes; this mod
 * has no behavior of its own.
 */
@Mod(SomeGooglyGameTestMod.MOD_ID)
public final class SomeGooglyGameTestMod {
    /** Creates a SomeGooglyGameTestMod. */
    public SomeGooglyGameTestMod() {}

    /** The gametest dev-mod's id, as declared in its mods.toml. */
    public static final String MOD_ID = "somegoogly_gametest";
}

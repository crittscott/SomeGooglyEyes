package com.github.crittscott.somegoogly.gametest;

import net.neoforged.fml.common.Mod;

/** Hosts the NeoForge GameTest discovery classes as a separate dev-only mod. */
@Mod(SomeGooglyGameTestMod.MOD_ID)
public final class SomeGooglyGameTestMod {
    /** Creates a SomeGooglyGameTestMod. */
    public SomeGooglyGameTestMod() {}

    /** The gametest dev-mod's id, as declared in its mods.toml. */
    public static final String MOD_ID = "somegoogly_gametest";
}

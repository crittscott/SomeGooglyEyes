package com.github.crittscott.somegoogly.platform.fabric;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

/** Fabric implementation of the shared spawn-finalization boundary. */
public final class MobSpawningImpl {

    private MobSpawningImpl() {}

    /**
     * Calls {@link Mob#finalizeSpawn} directly, since Fabric has no event that could cancel it.
     *
     * @param mob the mob to finalize
     * @param level the level the mob is spawning into
     * @param reason the spawn type passed to finalization
     * @return always true
     */
    public static boolean finalizeSpawn(Mob mob, ServerLevel level, MobSpawnType reason) {
        mob.finalizeSpawn(
                level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null, null);
        return true;
    }
}

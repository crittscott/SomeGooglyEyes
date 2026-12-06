package com.github.crittscott.somegoogly.platform.fabric;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;

/** Fabric implementation of the shared spawn-finalization boundary. */
public final class MobSpawningImpl {

    private MobSpawningImpl() {}

    /**
     * Finalize {@code mob} at its current position without firing a platform event.
     *
     * @param mob the mob to finalize
     * @param level the level the mob is spawning into
     * @param reason the spawn type passed to finalization
     * @return always true
     */
    public static boolean finalizeSpawn(Mob mob, ServerLevel level, EntitySpawnReason reason) {
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null);
        return true;
    }
}

package com.github.crittscott.somegoogly.platform.neoforge;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.EventHooks;

/**
 * NeoForge implementation of the shared spawn-finalization boundary, through {@code
 * FinalizeSpawnEvent}.
 */
public final class MobSpawningImpl {

    private MobSpawningImpl() {}

    /**
     * Finalize {@code mob} at its current position through NeoForge's finalize-spawn hook.
     *
     * @param mob the mob to finalize
     * @param level the level the mob is spawning into
     * @param reason the spawn type passed to finalization
     * @return false when a finalize-spawn listener cancelled the spawn, otherwise true
     */
    public static boolean finalizeSpawn(Mob mob, ServerLevel level, EntitySpawnReason reason) {
        EventHooks.finalizeMobSpawn(
                mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null);
        return !mob.isSpawnCancelled();
    }
}

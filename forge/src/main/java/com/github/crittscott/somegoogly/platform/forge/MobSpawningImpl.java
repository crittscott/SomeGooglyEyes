package com.github.crittscott.somegoogly.platform.forge;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Forge implementation of the shared spawn-finalization boundary, through the finalize-spawn event.
 */
public final class MobSpawningImpl {

    private MobSpawningImpl() {}

    /**
     * Finalize {@code mob} through Forge's finalize-spawn event, which a listener may cancel.
     *
     * @param mob the mob to finalize
     * @param level the level the mob is spawning into
     * @param reason the spawn type passed to finalization
     * @return false when a listener cancelled the spawn, otherwise true
     */
    public static boolean finalizeSpawn(Mob mob, ServerLevel level, MobSpawnType reason) {
        ForgeEventFactory.onFinalizeSpawn(
                mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null, null);
        return !mob.isSpawnCancelled();
    }
}

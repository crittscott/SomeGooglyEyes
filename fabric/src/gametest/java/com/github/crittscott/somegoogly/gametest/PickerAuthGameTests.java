package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link PickerAuthGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class PickerAuthGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the picker auth game tests. */
    public PickerAuthGameTests() {}

    /**
     * Checks that bulk spawn continues beyond nearby chunks.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void bulkSpawnContinuesBeyondNearbyChunks(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.bulkSpawnContinuesBeyondNearbyChunks(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that picker requests throttle per tick.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void pickerRequestsThrottlePerTick(GameTestHelper helper) {
        PickerAuthGameTestsLogic.pickerRequestsThrottlePerTick(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that spawn-all has a server-wide cooldown.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void spawnAllHasAServerWideCooldown(GameTestHelper helper) {
        PickerAuthGameTestsLogic.spawnAllHasAServerWideCooldown(helper);
    }

    /**
     * Checks that entity targeting stops at walls.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void entityTargetingStopsAtWalls(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.entityTargetingStopsAtWalls(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that picker commands fail for survival operators.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void pickerCommandsFailForSurvivalOperators(GameTestHelper helper) {
        PickerAuthGameTestsLogic.pickerCommandsFailForSurvivalOperators(
                helper, FakePlayer.get(helper.getLevel()));
    }
}

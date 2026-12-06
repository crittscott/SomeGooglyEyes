package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link SpawnGatingGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class SpawnGatingGameTests implements FabricGameTest {
    /** Creates the spawn gating game tests. */
    public SpawnGatingGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that a full percent grants eyes and zero denies them.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void fullPercentGrantsEyesAndZeroDeniesThem(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.fullPercentGrantsEyesAndZeroDeniesThem(helper);
    }

    /**
     * Checks that only eyed mobs store a variant roll.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void onlyEyedMobsStoreAVariantRoll(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.onlyEyedMobsStoreAVariantRoll(helper);
    }
}

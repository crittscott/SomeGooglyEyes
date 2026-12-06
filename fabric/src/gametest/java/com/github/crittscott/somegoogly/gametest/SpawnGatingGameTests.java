package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link SpawnGatingGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class SpawnGatingGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the spawn gating game tests. */
    public SpawnGatingGameTests() {}

    /**
     * Checks that a full percent grants eyes and zero denies them.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void fullPercentGrantsEyesAndZeroDeniesThem(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.fullPercentGrantsEyesAndZeroDeniesThem(helper);
    }

    /**
     * Checks that only eyed mobs store a variant roll.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void onlyEyedMobsStoreAVariantRoll(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.onlyEyedMobsStoreAVariantRoll(helper);
    }
}

package com.github.crittscott.somegoogly.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * NeoForge GameTest entry points for {@link SpawnGatingGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class SpawnGatingGameTests {

    private SpawnGatingGameTests() {}

    /**
     * {@code globalPercent = 100} always grants eyes and {@code 0} never does.
     *
     * @param helper the game-test helper
     */
    public static void fullPercentGrantsEyesAndZeroDeniesThem(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.fullPercentGrantsEyesAndZeroDeniesThem(helper);
    }

    /**
     * Only a mob that gets eyes stores a placement roll, and one switched on later draws its own.
     *
     * @param helper the game-test helper
     */
    public static void onlyEyedMobsStoreAVariantRoll(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.onlyEyedMobsStoreAVariantRoll(helper);
    }
}

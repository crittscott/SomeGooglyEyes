package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * NeoForge GameTest entry points for {@link SpawnGatingGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SpawnGatingGameTests {

    private static final String TEMPLATE = "empty";

    private SpawnGatingGameTests() {}

    /**
     * {@code globalPercent = 100} always grants eyes and {@code 0} never does.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void fullPercentGrantsEyesAndZeroDeniesThem(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.fullPercentGrantsEyesAndZeroDeniesThem(helper);
    }

    /**
     * Only a mob that gets eyes stores a placement roll, and one switched on later draws its own.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void onlyEyedMobsStoreAVariantRoll(GameTestHelper helper) {
        SpawnGatingGameTestsLogic.onlyEyedMobsStoreAVariantRoll(helper);
    }
}

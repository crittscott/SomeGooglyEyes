package com.github.crittscott.somegoogly.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * NeoForge GameTest entry points for {@link PickerFreezeGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class PickerFreezeGameTests {

    private PickerFreezeGameTests() {}

    /**
     * Choosing a mob freezes it, and releasing it restores its AI.
     *
     * @param helper the game-test helper
     */
    public static void freezeCapturesAndUnfreezeRestores(GameTestHelper helper) {
        PickerFreezeGameTestsLogic.freezeCapturesAndUnfreezeRestores(helper);
    }

    /**
     * A mob that had no AI before the picker keeps none after release.
     *
     * @param helper the game-test helper
     */
    public static void freezePreservesAlreadyForcedNoAi(GameTestHelper helper) {
        PickerFreezeGameTestsLogic.freezePreservesAlreadyForcedNoAi(helper);
    }

    /**
     * Only one player may edit a mob at a time.
     *
     * @param helper the game-test helper
     */
    public static void freezeRefusesSecondEditor(GameTestHelper helper) {
        PickerFreezeGameTestsLogic.freezeRefusesSecondEditor(helper);
    }

    /**
     * Choosing a new mob releases the previous one.
     *
     * @param helper the game-test helper
     */
    public static void switchingMobsReleasesThePreviousOne(GameTestHelper helper) {
        PickerFreezeGameTestsLogic.switchingMobsReleasesThePreviousOne(helper);
    }

    /**
     * A mob left frozen by a crash recovers when it next loads.
     *
     * @param helper the game-test helper
     */
    public static void staleMarkerIsRestoredOnJoin(GameTestHelper helper) {
        PickerFreezeGameTestsLogic.staleMarkerIsRestoredOnJoin(helper);
    }

    /**
     * A chosen mob whose chunk reloads mid-edit stays frozen.
     *
     * @param helper the game-test helper
     */
    public static void joinDuringLiveEditReassertsTheFreeze(GameTestHelper helper) {
        PickerFreezeGameTestsLogic.joinDuringLiveEditReassertsTheFreeze(helper);
    }
}

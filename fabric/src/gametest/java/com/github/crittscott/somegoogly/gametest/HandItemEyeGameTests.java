package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link HandItemEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class HandItemEyeGameTests implements FabricGameTest {
    /** Creates the hand item eye game tests. */
    public HandItemEyeGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that hand eyes follow world gravity across views.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesFollowWorldGravityAcrossViews(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesFollowWorldGravityAcrossViews(helper);
    }

    /**
     * Checks that hand eyes react to holder motion.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesReactToHolderMotion(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesReactToHolderMotion(helper);
    }

    /**
     * Checks that hand eyes replace contents and honor gates.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesReplaceContentsAndHonorGates(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesReplaceContentsAndHonorGates(helper);
    }

    /**
     * Checks that hand eyes retire unloaded and hidden holders.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesRetireUnloadedAndHiddenHolders(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesRetireUnloadedAndHiddenHolders(helper);
    }

    /**
     * Checks that hand eyes separate holders and hands.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesSeparateHoldersAndHands(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesSeparateHoldersAndHands(helper);
    }

    /**
     * Checks that hand eyes use the world clock and pause.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesUseWorldClockAndPause(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesUseWorldClockAndPause(helper);
    }

    /**
     * Checks that a hand head uses its configured layout.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void handHeadUsesConfiguredLayout(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handHeadUsesConfiguredLayout(helper);
    }
}

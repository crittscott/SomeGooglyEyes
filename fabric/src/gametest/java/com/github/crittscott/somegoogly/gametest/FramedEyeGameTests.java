package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link FramedEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class FramedEyeGameTests implements FabricGameTest {

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that a framed eye filters items.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeFiltersItems(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeFiltersItems(helper);
    }

    /**
     * Checks that a framed eye follows mounted gravity.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeFollowsMountedGravity(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeFollowsMountedGravity(helper);
    }

    /**
     * Checks that a framed eye handles short intervals and time jumps.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeHandlesShortIntervalsAndTimeJumps(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeHandlesShortIntervalsAndTimeJumps(helper);
    }

    /**
     * Checks that a framed eye honors ambient settings.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeHonorsAmbientSettings(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeHonorsAmbientSettings(helper);
    }

    /**
     * Checks that a framed eye plays single-eye expressions.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyePlaysSingleEyeExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyePlaysSingleEyeExpressions(helper);
    }

    /**
     * Checks that a framed eye reconstructs expressions.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeReconstructsExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeReconstructsExpressions(helper);
    }

    /**
     * Checks that a framed eye releases expression overlays.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeReleasesExpressionOverlays(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeReleasesExpressionOverlays(helper);
    }

    /**
     * Checks that a framed eye uses independent schedules.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeUsesIndependentSchedules(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeUsesIndependentSchedules(helper);
    }

    /**
     * Checks that a framed head allows paired expressions.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadAllowsPairedExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadAllowsPairedExpressions(helper);
    }

    /**
     * Checks that a framed head invalidates changed items.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadInvalidatesChangedItems(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadInvalidatesChangedItems(helper);
    }

    /**
     * Checks that a framed head reconstructs expressions.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadReconstructsExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadReconstructsExpressions(helper);
    }

    /**
     * Checks that a framed head uses its configured layout.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadUsesConfiguredLayout(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadUsesConfiguredLayout(helper);
    }
}

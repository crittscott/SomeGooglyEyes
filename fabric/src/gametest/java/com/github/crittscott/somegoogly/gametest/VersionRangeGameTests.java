package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link VersionRangeGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class VersionRangeGameTests implements FabricGameTest {
    /** Creates the version range game tests. */
    public VersionRangeGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that an exact version matches only itself.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void exactVersionMatchesOnlyItself(GameTestHelper helper) {
        VersionRangeGameTestsLogic.exactVersionMatchesOnlyItself(helper);
    }

    /**
     * Checks that a malformed range does not match.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void malformedRangeDoesNotMatch(GameTestHelper helper) {
        VersionRangeGameTestsLogic.malformedRangeDoesNotMatch(helper);
    }

    /**
     * Checks that range bounds respect inclusivity.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void rangeBoundsRespectInclusivity(GameTestHelper helper) {
        VersionRangeGameTestsLogic.rangeBoundsRespectInclusivity(helper);
    }

    /**
     * Checks that nearest picks the newest older generation.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void nearestPicksNewestOlderGeneration(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestPicksNewestOlderGeneration(helper);
    }

    /**
     * Checks that nearest picks the oldest newer generation on downgrade.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void nearestPicksOldestNewerGenerationOnDowngrade(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestPicksOldestNewerGenerationOnDowngrade(helper);
    }

    /**
     * Checks that a gap resolves to the older neighbor.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void nearestGapResolvesToOlderNeighbor(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestGapResolvesToOlderNeighbor(helper);
    }

    /**
     * Checks that nearest handles exact and malformed declarations.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void nearestHandlesExactAndMalformedDeclarations(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestHandlesExactAndMalformedDeclarations(helper);
    }

    /**
     * Checks that a shorter version pads with zero.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void shorterVersionPadsWithZero(GameTestHelper helper) {
        VersionRangeGameTestsLogic.shorterVersionPadsWithZero(helper);
    }

    /**
     * Checks how an optional mod's version range is synthesized.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void optionalModVersionRangeSynthesis(GameTestHelper helper) {
        VersionRangeGameTestsLogic.optionalModVersionRangeSynthesis(helper);
    }

    /**
     * Checks that long segments compare as numbers.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void longSegmentsCompareAsNumbers(GameTestHelper helper) {
        VersionRangeGameTestsLogic.longSegmentsCompareAsNumbers(helper);
    }

    /**
     * Checks that loader names do not change a version.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void loaderNamesDoNotChangeAVersion(GameTestHelper helper) {
        VersionRangeGameTestsLogic.loaderNamesDoNotChangeAVersion(helper);
    }
}

package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link VersionRangeGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class VersionRangeGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the version range game tests. */
    public VersionRangeGameTests() {}

    /**
     * Checks that an exact version matches only itself.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void exactVersionMatchesOnlyItself(GameTestHelper helper) {
        VersionRangeGameTestsLogic.exactVersionMatchesOnlyItself(helper);
    }

    /**
     * Checks that a malformed range does not match.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void malformedRangeDoesNotMatch(GameTestHelper helper) {
        VersionRangeGameTestsLogic.malformedRangeDoesNotMatch(helper);
    }

    /**
     * Checks that range bounds respect inclusivity.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void rangeBoundsRespectInclusivity(GameTestHelper helper) {
        VersionRangeGameTestsLogic.rangeBoundsRespectInclusivity(helper);
    }

    /**
     * Checks that nearest picks the newest older generation.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void nearestPicksNewestOlderGeneration(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestPicksNewestOlderGeneration(helper);
    }

    /**
     * Checks that nearest picks the oldest newer generation on downgrade.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void nearestPicksOldestNewerGenerationOnDowngrade(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestPicksOldestNewerGenerationOnDowngrade(helper);
    }

    /**
     * Checks that a gap resolves to the older neighbor.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void nearestGapResolvesToOlderNeighbor(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestGapResolvesToOlderNeighbor(helper);
    }

    /**
     * Checks that nearest handles exact and malformed declarations.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void nearestHandlesExactAndMalformedDeclarations(GameTestHelper helper) {
        VersionRangeGameTestsLogic.nearestHandlesExactAndMalformedDeclarations(helper);
    }

    /**
     * Checks that a shorter version pads with zero.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void shorterVersionPadsWithZero(GameTestHelper helper) {
        VersionRangeGameTestsLogic.shorterVersionPadsWithZero(helper);
    }

    /**
     * Checks how an optional mod's version range is synthesized.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void optionalModVersionRangeSynthesis(GameTestHelper helper) {
        VersionRangeGameTestsLogic.optionalModVersionRangeSynthesis(helper);
    }

    /**
     * Checks that loader names do not change a version.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void loaderNamesDoNotChangeAVersion(GameTestHelper helper) {
        VersionRangeGameTestsLogic.loaderNamesDoNotChangeAVersion(helper);
    }

    /**
     * Checks that long segments compare as numbers.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void longSegmentsCompareAsNumbers(GameTestHelper helper) {
        VersionRangeGameTestsLogic.longSegmentsCompareAsNumbers(helper);
    }
}

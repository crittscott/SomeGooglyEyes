package com.github.crittscott.somegoogly.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * NeoForge GameTest entry points for {@link EyeConfigLimitsGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class EyeConfigLimitsGameTests {

    private EyeConfigLimitsGameTests() {}

    /**
     * {@code crossTarget} must name a different eye in the same head, or be {@link
     * com.github.crittscott.somegoogly.eye.EyePlacement#NO_CROSS_TARGET}.
     *
     * @param helper the game-test helper
     */
    public static void crossTargetMustReferenceAnotherEyeInTheSameHead(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.crossTargetMustReferenceAnotherEyeInTheSameHead(helper);
    }

    /**
     * A variant weight must be finite and nonnegative.
     *
     * @param helper the game-test helper
     */
    public static void variantWeightMustBeNonnegative(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.variantWeightMustBeNonnegative(helper);
    }

    /**
     * Position, scale/depth, and angle each have a finite hard range.
     *
     * @param helper the game-test helper
     */
    public static void numericPlacementBoundsAreEnforced(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.numericPlacementBoundsAreEnforced(helper);
    }

    /**
     * The per-container count caps reject before the object graph is walked.
     *
     * @param helper the game-test helper
     */
    public static void containerCountCapsAreEnforced(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.containerCountCapsAreEnforced(helper);
    }
}

package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link EyeConfigLimitsGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class EyeConfigLimitsGameTests implements FabricGameTest {
    /** Creates the eye config limits game tests. */
    public EyeConfigLimitsGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that a cross target must reference another eye in the same head.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void crossTargetMustReferenceAnotherEyeInTheSameHead(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.crossTargetMustReferenceAnotherEyeInTheSameHead(helper);
    }

    /**
     * Checks that a variant weight must be nonnegative.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void variantWeightMustBeNonnegative(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.variantWeightMustBeNonnegative(helper);
    }

    /**
     * Checks that numeric placement bounds are enforced.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void numericPlacementBoundsAreEnforced(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.numericPlacementBoundsAreEnforced(helper);
    }

    /**
     * Checks that container count caps are enforced.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void containerCountCapsAreEnforced(GameTestHelper helper) {
        EyeConfigLimitsGameTestsLogic.containerCountCapsAreEnforced(helper);
    }
}

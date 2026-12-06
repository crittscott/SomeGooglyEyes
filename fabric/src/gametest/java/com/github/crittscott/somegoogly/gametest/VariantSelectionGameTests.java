package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link VariantSelectionGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class VariantSelectionGameTests implements FabricGameTest {
    /** Creates the variant selection game tests. */
    public VariantSelectionGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that cumulative weight boundaries pick the expected variant.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void cumulativeWeightBoundariesPickExpectedVariant(GameTestHelper helper) {
        VariantSelectionGameTestsLogic.cumulativeWeightBoundariesPickExpectedVariant(helper);
    }

    /**
     * Checks that degenerate configs fall to the first variant.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void degenerateConfigsFallToFirstVariant(GameTestHelper helper) {
        VariantSelectionGameTestsLogic.degenerateConfigsFallToFirstVariant(helper);
    }
}

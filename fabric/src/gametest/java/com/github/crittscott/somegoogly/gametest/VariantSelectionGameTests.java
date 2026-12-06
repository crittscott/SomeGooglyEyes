package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link VariantSelectionGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class VariantSelectionGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the variant selection game tests. */
    public VariantSelectionGameTests() {}

    /**
     * Checks that cumulative weight boundaries pick the expected variant.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void cumulativeWeightBoundariesPickExpectedVariant(GameTestHelper helper) {
        VariantSelectionGameTestsLogic.cumulativeWeightBoundariesPickExpectedVariant(helper);
    }

    /**
     * Checks that degenerate configs fall to the first variant.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void degenerateConfigsFallToFirstVariant(GameTestHelper helper) {
        VariantSelectionGameTestsLogic.degenerateConfigsFallToFirstVariant(helper);
    }
}

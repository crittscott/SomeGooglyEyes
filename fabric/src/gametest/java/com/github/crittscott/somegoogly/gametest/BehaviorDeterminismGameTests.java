package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link BehaviorDeterminismGameTestsLogic}; see that class for
 * the actual assertions.
 */
public final class BehaviorDeterminismGameTests implements FabricGameTest {
    /** Creates the behavior determinism game tests. */
    public BehaviorDeterminismGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that every behavior is seed-deterministic over its whole run.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void everyBehaviorIsSeedDeterministicOverItsRun(GameTestHelper helper) {
        BehaviorDeterminismGameTestsLogic.everyBehaviorIsSeedDeterministicOverItsRun(helper);
    }
}

package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link HeldEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class HeldEyeGameTests implements FabricGameTest {
    /** Creates the held eye game tests. */
    public HeldEyeGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that a held eye bulges when hurt.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeBulgesWhenHurt(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeBulgesWhenHurt(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye honors server settings.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeHonorsServerSettings(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeHonorsServerSettings(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye plays idle behaviors.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyePlaysIdleBehaviors(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyePlaysIdleBehaviors(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye resets when put away.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeResetsWhenPutAway(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeResetsWhenPutAway(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye swirls when healed.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_held_heal")
    public static void heldEyeSwirlsWhenHealed(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeSwirlsWhenHealed(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye winks alone.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeWinksAlone(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeWinksAlone(helper, FakePlayer.get(helper.getLevel()));
    }
}

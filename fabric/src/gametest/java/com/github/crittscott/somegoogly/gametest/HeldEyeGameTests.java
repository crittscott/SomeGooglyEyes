package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link HeldEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class HeldEyeGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the held eye game tests. */
    public HeldEyeGameTests() {}

    /**
     * Checks that a held eye bulges when hurt.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void heldEyeBulgesWhenHurt(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeBulgesWhenHurt(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye honors server settings.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void heldEyeHonorsServerSettings(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeHonorsServerSettings(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye plays idle behaviors.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void heldEyePlaysIdleBehaviors(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyePlaysIdleBehaviors(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye resets when put away.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void heldEyeResetsWhenPutAway(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeResetsWhenPutAway(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye swirls when healed.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:held_eye_swirls_when_healed")
    public void heldEyeSwirlsWhenHealed(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeSwirlsWhenHealed(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a held eye winks alone.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void heldEyeWinksAlone(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeWinksAlone(helper, FakePlayer.get(helper.getLevel()));
    }
}

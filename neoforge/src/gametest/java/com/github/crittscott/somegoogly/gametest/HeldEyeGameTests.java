package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * NeoForge GameTest entry points for {@link HeldEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HeldEyeGameTests {

    private static final String TEMPLATE = "empty";

    private HeldEyeGameTests() {}

    /**
     * A held eye bulges when its holder takes non-player damage, visibly to other viewers too.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeBulgesWhenHurt(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeBulgesWhenHurt(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * A held eye skips hit growth and heal swirl while the server switches them off.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeHonorsServerSettings(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeHonorsServerSettings(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * A held eye keeps a stable ambient blink on the same pupil.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyePlaysIdleBehaviors(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyePlaysIdleBehaviors(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * Putting a held eye away retires its hand simulation and received reaction.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeResetsWhenPutAway(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeResetsWhenPutAway(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * A held eye swirls when its holder heals, but not again within the heal cooldown.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_held_heal")
    public static void heldEyeSwirlsWhenHealed(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeSwirlsWhenHealed(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * A single held eye blinks closed and never selects the paired cross-eye expression.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void heldEyeWinksAlone(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeWinksAlone(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }
}

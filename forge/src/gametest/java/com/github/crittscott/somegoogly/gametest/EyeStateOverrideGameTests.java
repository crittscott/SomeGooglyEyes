package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Forge GameTest entry points for {@link EyeStateOverrideGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EyeStateOverrideGameTests {

    private static final String TEMPLATE = "empty";

    private EyeStateOverrideGameTests() {}

    /**
     * The admin appearance commands set and clear iris and cornea tint and glow; glow survives a
     * tint clear.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void adminAppearanceCommands(GameTestHelper helper) {
        EyeStateOverrideGameTestsLogic.adminAppearanceCommands(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * The admin eyes command toggles a mob's eyes, and the behavior command starts one behavior at
     * a time.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void adminEyesAndBehaviorCommands(GameTestHelper helper) {
        EyeStateOverrideGameTestsLogic.adminEyesAndBehaviorCommands(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * Admin eye commands refuse non-operators, missing targets, and invalid color arguments.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void adminCommandsRefuseUnauthorizedOrInvalidUse(GameTestHelper helper) {
        EyeStateOverrideGameTestsLogic.adminCommandsRefuseUnauthorizedOrInvalidUse(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }
}

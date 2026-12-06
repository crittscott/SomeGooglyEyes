package com.github.crittscott.somegoogly.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * NeoForge GameTest entry points for {@link EyeStateOverrideGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class EyeStateOverrideGameTests {

    private EyeStateOverrideGameTests() {}

    /**
     * The admin appearance commands set and clear iris and cornea tint and glow; glow survives a
     * tint clear.
     *
     * @param helper the game-test helper
     */
    public static void adminAppearanceCommands(GameTestHelper helper) {
        EyeStateOverrideGameTestsLogic.adminAppearanceCommands(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * Admin eye commands refuse non-operators, missing targets, and invalid color arguments.
     *
     * @param helper the game-test helper
     */
    public static void adminCommandsRefuseUnauthorizedOrInvalidUse(GameTestHelper helper) {
        EyeStateOverrideGameTestsLogic.adminCommandsRefuseUnauthorizedOrInvalidUse(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * The admin eyes command toggles a mob's eyes, and the behavior command starts one behavior at
     * a time.
     *
     * @param helper the game-test helper
     */
    public static void adminEyesAndBehaviorCommands(GameTestHelper helper) {
        EyeStateOverrideGameTestsLogic.adminEyesAndBehaviorCommands(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }
}

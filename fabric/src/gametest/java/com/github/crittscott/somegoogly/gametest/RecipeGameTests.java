package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link RecipeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class RecipeGameTests implements FabricGameTest {
    /** Creates the recipe game tests. */
    public RecipeGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that cobweb clears all overrides.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void cobwebClearsAllOverrides(GameTestHelper helper) {
        RecipeGameTestsLogic.cobwebClearsAllOverrides(helper);
    }

    /**
     * Dye sets the iris color and keeps the eye's other data. In game: rename a Googly Eye in an
     * anvil and craft it with red dye; the result keeps the name and its tooltip shows an iris
     * color.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void dyeSetsIrisAndKeepsUnrelatedComponent(GameTestHelper helper) {
        RecipeGameTestsLogic.dyeSetsIrisAndKeepsUnrelatedComponent(helper);
    }

    /**
     * Checks that glowstone and redstone toggle glow.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void glowstoneAndRedstoneToggleGlow(GameTestHelper helper) {
        RecipeGameTestsLogic.glowstoneAndRedstoneToggleGlow(helper);
    }

    /**
     * Checks that two eyes do not match.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void twoEyesDoNotMatch(GameTestHelper helper) {
        RecipeGameTestsLogic.twoEyesDoNotMatch(helper);
    }

    /**
     * Checks that the Slimy Eye carries the eye's appearance.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void slimyEyeCarriesTheEyesAppearance(GameTestHelper helper) {
        RecipeGameTestsLogic.slimyEyeCarriesTheEyesAppearance(helper);
    }

    /**
     * Checks that the Slimy Eye recipe unlocks by advancement.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void slimyEyeRecipeUnlocksByAdvancement(GameTestHelper helper) {
        RecipeGameTestsLogic.slimyEyeRecipeUnlocksByAdvancement(helper);
    }
}

package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link RecipeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class RecipeGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that cobweb clears all overrides.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void cobwebClearsAllOverrides(GameTestHelper helper) {
        RecipeGameTestsLogic.cobwebClearsAllOverrides(helper);
    }

    /**
     * Dye sets the iris color and keeps the eye's other data. In game: rename a Googly Eye in an
     * anvil and craft it with red dye; the result keeps the name and its tooltip shows an iris
     * color.
     *
     * @param helper the game-test helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void dyeSetsIrisAndKeepsUnrelatedComponent(GameTestHelper helper) {
        RecipeGameTestsLogic.dyeSetsIrisAndKeepsUnrelatedComponent(helper);
    }

    /**
     * Checks that glowstone and redstone toggle glow.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void glowstoneAndRedstoneToggleGlow(GameTestHelper helper) {
        RecipeGameTestsLogic.glowstoneAndRedstoneToggleGlow(helper);
    }

    /**
     * Checks that two eyes do not match.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void twoEyesDoNotMatch(GameTestHelper helper) {
        RecipeGameTestsLogic.twoEyesDoNotMatch(helper);
    }

    /**
     * Checks that the Slimy Eye carries the eye's appearance.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void slimyEyeCarriesTheEyesAppearance(GameTestHelper helper) {
        RecipeGameTestsLogic.slimyEyeCarriesTheEyesAppearance(helper);
    }

    /**
     * Checks that the Slimy Eye recipe unlocks by advancement.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void slimyEyeRecipeUnlocksByAdvancement(GameTestHelper helper) {
        RecipeGameTestsLogic.slimyEyeRecipeUnlocksByAdvancement(helper);
    }

    /** Creates the recipe game tests. */
    public RecipeGameTests() {}
}

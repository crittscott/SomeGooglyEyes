package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link EyeItemServiceGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class EyeItemServiceGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the eye item service game tests. */
    public EyeItemServiceGameTests() {}

    /**
     * Checks that an Optometrist interaction harvests eyes for one durability.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void optometristInteractHarvestsEyesForOneDurability(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.optometristInteractHarvestsEyesForOneDurability(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that an Optometrist interaction passes when not applicable.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void optometristInteractPassesWhenNotApplicable(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.optometristInteractPassesWhenNotApplicable(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that Optometrist rolls only onto shears and books.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void optometristRollsOnlyOntoShearsAndBooks(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.optometristRollsOnlyOntoShearsAndBooks(helper);
    }

    /**
     * Checks that self-removal with shears drops an eye and costs durability.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void selfRemoveWithShearsDropsAnEyeAndCostsDurability(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.selfRemoveWithShearsDropsAnEyeAndCostsDurability(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that another player's eyes follow the PvP rules.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void anotherPlayersEyesFollowThePvpRules(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.anotherPlayersEyesFollowThePvpRules(helper);
    }
}

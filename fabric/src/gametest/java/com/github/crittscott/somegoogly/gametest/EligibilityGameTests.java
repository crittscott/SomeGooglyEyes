package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link EligibilityGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class EligibilityGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the eligibility game tests. */
    public EligibilityGameTests() {}

    /**
     * Checks that a Slimy Eye applies only to eligible targets.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void slimyEyeAppliesOnlyToEligibleTargets(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeAppliesOnlyToEligibleTargets(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a Slimy Eye refuses an already-eyed target.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void slimyEyeRefusesAnAlreadyEyedTarget(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeRefusesAnAlreadyEyedTarget(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a Slimy Eye rerolls the placement variant.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void slimyEyeRerollsThePlacementVariant(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeRerollsThePlacementVariant(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that {@code canEverWearEyes} spans both age buckets.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void canEverWearEyesSpansBothAgeBuckets(GameTestHelper helper) {
        EligibilityGameTestsLogic.canEverWearEyesSpansBothAgeBuckets(helper);
    }

    /**
     * Checks that the natural decision respects the master toggle and is one-shot.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void naturalDecisionRespectsMasterToggleAndIsOneShot(GameTestHelper helper) {
        EligibilityGameTestsLogic.naturalDecisionRespectsMasterToggleAndIsOneShot(helper);
    }

    /**
     * Checks that creative Slimy Eye application does not consume it.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void slimyEyeCreativeApplicationDoesNotConsume(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeCreativeApplicationDoesNotConsume(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that applying a Slimy Eye to oneself requires sneaking.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void slimyEyeSelfApplyRequiresSneak(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeSelfApplyRequiresSneak(
                helper, FakePlayer.get(helper.getLevel()));
    }
}

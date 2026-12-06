package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * NeoForge GameTest entry points for {@link EligibilityGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EligibilityGameTests {

    private static final String TEMPLATE = "empty";

    private EligibilityGameTests() {}

    /**
     * A Slimy Eye applies only to an eligible, eyeless mob, and only while the mod is enabled.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void slimyEyeAppliesOnlyToEligibleTargets(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeAppliesOnlyToEligibleTargets(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * An already-eyed mob refuses a Slimy Eye, keeps its look, and gets the click for its own use.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void slimyEyeRefusesAnAlreadyEyedTarget(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeRefusesAnAlreadyEyedTarget(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * Each application draws a fresh placement.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void slimyEyeRerollsThePlacementVariant(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeRerollsThePlacementVariant(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * {@link com.github.crittscott.somegoogly.config.ServerEyeConfigs#canEverWearEyes} consults
     * <b>both</b> age buckets, so the at-spawn roll is offered to a mob that only has a config for
     * the life stage it is not currently in — otherwise it would store {@code hasGooglyEyes=false}
     * for life and never gain eyes on aging.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void canEverWearEyesSpansBothAgeBuckets(GameTestHelper helper) {
        EligibilityGameTestsLogic.canEverWearEyesSpansBothAgeBuckets(helper);
    }

    /**
     * The natural-eye decision in {@link
     * com.github.crittscott.somegoogly.server.ServerServices#onLivingEntityLoaded}: {@code
     * googlyEyesEnabled} suppresses the roll but the entity is still marked initialized, and a
     * later load never revisits an entity that already has a decision and a variant roll.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void naturalDecisionRespectsMasterToggleAndIsOneShot(GameTestHelper helper) {
        EligibilityGameTestsLogic.naturalDecisionRespectsMasterToggleAndIsOneShot(helper);
    }

    /**
     * A creative slimy-eye application succeeds and gains the target eyes, but spends no eye from
     * the stack.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void slimyEyeCreativeApplicationDoesNotConsume(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeCreativeApplicationDoesNotConsume(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * {@link com.github.crittscott.somegoogly.item.SlimyEyeItem#use}: only a sneaking use aimed at
     * nothing applies the eye to the player; a plain right-click passes, and so does a sneaking one
     * aimed at a mob or a block, which vanilla also routes here when the click on that target
     * passes.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void slimyEyeSelfApplyRequiresSneak(GameTestHelper helper) {
        EligibilityGameTestsLogic.slimyEyeSelfApplyRequiresSneak(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }
}

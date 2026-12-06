package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link BehaviorSchedulerGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class BehaviorSchedulerGameTests implements FabricGameTest {
    /** Creates the behavior scheduler game tests. */
    public BehaviorSchedulerGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that affection events play the love behavior.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_affectioneventsplaylove")
    public static void affectionEventsPlayLove(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.affectionEventsPlayLove(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that an aiming archer winks.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aimingArcherWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingArcherWinks(helper);
    }

    /**
     * Checks that an aiming player winks.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aimingPlayerWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingPlayerWinks(helper);
    }

    /**
     * Checks that anger follows the entity's lifetime.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angerFollowsEntityLifetime(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angerFollowsEntityLifetime(helper);
    }

    /**
     * Checks that angry mobs have red pupils.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angryMobsHaveRedPupils(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angryMobsHaveRedPupils(helper);
    }

    /**
     * Checks that a creepy enderman pulses.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void creepyEndermanPulses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.creepyEndermanPulses(helper);
    }

    /**
     * Checks that an eyeless tracked mob ignores game events.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyelessTrackedMobIgnoresGameEvents(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.eyelessTrackedMobIgnoresGameEvents(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that game-event triggers respect the config.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_gameeventtriggersrespectconfig")
    public static void gameEventTriggersRespectConfig(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.gameEventTriggersRespectConfig(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that the heal swirl is rate-limited.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_healswirlisratelimited")
    public static void healSwirlIsRateLimited(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healSwirlIsRateLimited(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that milking plays the grow behavior.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_milkingplaysgrow")
    public static void milkingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.milkingPlaysGrow(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that one behavior plays at a time until it elapses.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_onebehavioratatimeuntilitelapses")
    public static void oneBehaviorAtATimeUntilItElapses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.oneBehaviorAtATimeUntilItElapses(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a ramming goat squints.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void rammingGoatSquints(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.rammingGoatSquints(helper);
    }

    /**
     * Checks that server-only anger is shared.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void serverOnlyAngerIsShared(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.serverOnlyAngerIsShared(helper);
    }

    /**
     * Checks that shearing plays the grow behavior.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void shearingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.shearingPlaysGrow(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a sleeping mob plays no behaviors.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_sleepingmobplaysnobehaviors")
    public static void sleepingMobPlaysNoBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingMobPlaysNoBehaviors(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a sleeping villager closes its lids.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void sleepingVillagerClosesLids(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingVillagerClosesLids(helper);
    }

    /**
     * Checks that a swelling creeper rattles.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void swellingCreeperRattles(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.swellingCreeperRattles(helper);
    }

    /**
     * Checks that switched-off ongoing behaviors stay neutral.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void switchedOffOngoingBehaviorsStayNeutral(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.switchedOffOngoingBehaviorsStayNeutral(helper);
    }

    /**
     * Checks that received expressions outlive render trackers.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void receivedExpressionsOutliveRenderTrackers(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.receivedExpressionsOutliveRenderTrackers(helper);
    }

    /**
     * Checks that disabled eyes suspend automatic behaviors.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_disabledeyessuspendautomaticbehaviors")
    public static void disabledEyesSuspendAutomaticBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.disabledEyesSuspendAutomaticBehaviors(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a completed trade swirls eyes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void completedTradeSwirlsEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.completedTradeSwirlsEyes(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a heal at full health plays no swirl.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_healatfullhealthplaysnoswirl")
    public static void healAtFullHealthPlaysNoSwirl(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healAtFullHealthPlaysNoSwirl(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a player's hit bulges eyes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void playerHitBulgesEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.playerHitBulgesEyes(
                helper, FakePlayer.get(helper.getLevel()));
    }
}

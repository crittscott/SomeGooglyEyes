package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link BehaviorSchedulerGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class BehaviorSchedulerGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that affection events play the love behavior.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:affection_events_play_love")
    public void affectionEventsPlayLove(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.affectionEventsPlayLove(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /** Creates the behavior scheduler game tests. */
    public BehaviorSchedulerGameTests() {}

    /**
     * Checks that an aiming archer winks.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void aimingArcherWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingArcherWinks(helper);
    }

    /**
     * Checks that an aiming player winks.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void aimingPlayerWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingPlayerWinks(helper);
    }

    /**
     * Checks that anger follows the entity's lifetime.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void angerFollowsEntityLifetime(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angerFollowsEntityLifetime(helper);
    }

    /**
     * Checks that angry mobs have red pupils.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void angryMobsHaveRedPupils(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angryMobsHaveRedPupils(helper);
    }

    /**
     * Checks that a creepy enderman pulses.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void creepyEndermanPulses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.creepyEndermanPulses(helper);
    }

    /**
     * Checks that an eyeless tracked mob ignores game events.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyelessTrackedMobIgnoresGameEvents(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.eyelessTrackedMobIgnoresGameEvents(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Runs {@code gameEventTriggersRespectConfig} from the common GameTest logic.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:game_event_triggers_respect_config")
    public void gameEventTriggersRespectConfig(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.gameEventTriggersRespectConfig(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that the heal swirl is rate-limited.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:heal_swirl_is_rate_limited")
    public void healSwirlIsRateLimited(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healSwirlIsRateLimited(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that milking plays the grow behavior.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 400, environment = "somegoogly:milking_plays_grow")
    public void milkingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.milkingPlaysGrow(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Runs {@code oneBehaviorAtATimeUntilItElapses} from the common GameTest logic.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:one_behavior_at_a_time_until_it_elapses")
    public void oneBehaviorAtATimeUntilItElapses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.oneBehaviorAtATimeUntilItElapses(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a ramming goat squints.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void rammingGoatSquints(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.rammingGoatSquints(helper);
    }

    /**
     * Checks that server-only anger is shared.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void serverOnlyAngerIsShared(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.serverOnlyAngerIsShared(helper);
    }

    /**
     * Checks that shearing plays the grow behavior.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void shearingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.shearingPlaysGrow(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Runs {@code sleepingMobPlaysNoBehaviors} from the common GameTest logic.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:sleeping_mob_plays_no_behaviors")
    public void sleepingMobPlaysNoBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingMobPlaysNoBehaviors(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a sleeping villager closes its lids.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void sleepingVillagerClosesLids(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingVillagerClosesLids(helper);
    }

    /**
     * Checks that a swelling creeper rattles.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void swellingCreeperRattles(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.swellingCreeperRattles(helper);
    }

    /**
     * Checks that switched-off ongoing behaviors stay neutral.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void switchedOffOngoingBehaviorsStayNeutral(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.switchedOffOngoingBehaviorsStayNeutral(helper);
    }

    /**
     * Checks that received expressions outlive render trackers.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void receivedExpressionsOutliveRenderTrackers(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.receivedExpressionsOutliveRenderTrackers(helper);
    }

    /**
     * Runs {@code disabledEyesSuspendAutomaticBehaviors} from the common GameTest logic.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:disabled_eyes_suspend_automatic_behaviors")
    public void disabledEyesSuspendAutomaticBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.disabledEyesSuspendAutomaticBehaviors(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a completed trade swirls eyes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void completedTradeSwirlsEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.completedTradeSwirlsEyes(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Runs {@code healAtFullHealthPlaysNoSwirl} from the common GameTest logic.
     *
     * @param helper the GameTest helper
     */
    @GameTest(
            structure = TEMPLATE,
            maxTicks = 400,
            environment = "somegoogly:heal_at_full_health_plays_no_swirl")
    public void healAtFullHealthPlaysNoSwirl(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healAtFullHealthPlaysNoSwirl(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that a player's hit bulges eyes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void playerHitBulgesEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.playerHitBulgesEyes(
                helper, FakePlayer.get(helper.getLevel()));
    }
}

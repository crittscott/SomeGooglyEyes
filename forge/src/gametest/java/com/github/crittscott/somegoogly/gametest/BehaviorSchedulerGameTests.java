package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;

/**
 * Forge GameTest entry points for {@link BehaviorSchedulerGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
public final class BehaviorSchedulerGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    private BehaviorSchedulerGameTests() {}

    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_affectioneventsplaylove")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void affectionEventsPlayLove(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.affectionEventsPlayLove(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aimingArcherWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingArcherWinks(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aimingPlayerWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingPlayerWinks(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angerFollowsEntityLifetime(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angerFollowsEntityLifetime(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angryMobsHaveRedPupils(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angryMobsHaveRedPupils(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void creepyEndermanPulses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.creepyEndermanPulses(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void eyelessTrackedMobIgnoresGameEvents(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.eyelessTrackedMobIgnoresGameEvents(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_gameeventtriggersrespectconfig")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void gameEventTriggersRespectConfig(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.gameEventTriggersRespectConfig(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_healswirlisratelimited")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void healSwirlIsRateLimited(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healSwirlIsRateLimited(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_milkingplaysgrow")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void milkingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.milkingPlaysGrow(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_onebehavioratatimeuntilitelapses")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void oneBehaviorAtATimeUntilItElapses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.oneBehaviorAtATimeUntilItElapses(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void rammingGoatSquints(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.rammingGoatSquints(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void serverOnlyAngerIsShared(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.serverOnlyAngerIsShared(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void shearingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.shearingPlaysGrow(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_sleepingmobplaysnobehaviors")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void sleepingMobPlaysNoBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingMobPlaysNoBehaviors(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void sleepingVillagerClosesLids(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingVillagerClosesLids(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void swellingCreeperRattles(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.swellingCreeperRattles(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void switchedOffOngoingBehaviorsStayNeutral(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.switchedOffOngoingBehaviorsStayNeutral(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void receivedExpressionsOutliveRenderTrackers(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.receivedExpressionsOutliveRenderTrackers(helper);
    }

    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_disabledeyessuspendautomaticbehaviors")
    public static void disabledEyesSuspendAutomaticBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.disabledEyesSuspendAutomaticBehaviors(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void completedTradeSwirlsEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.completedTradeSwirlsEyes(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_healatfullhealthplaysnoswirl")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void healAtFullHealthPlaysNoSwirl(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healAtFullHealthPlaysNoSwirl(
                helper, helper.makeMockServerPlayerInLevel());
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void playerHitBulgesEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.playerHitBulgesEyes(
                helper, helper.makeMockServerPlayerInLevel());
    }
}

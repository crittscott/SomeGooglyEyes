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

    /**
     * The vanilla affection events play love, through the server's entity-event broadcast, and only
     * while {@code loveOnAffection} is on; other entity events play nothing.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_affectioneventsplaylove")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void affectionEventsPlayLove(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.affectionEventsPlayLove(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * A skeleton drawing its bow squints the eye on its off-hand side and keeps the other open,
     * still plays behaviors while it does, and opens the eye again once it lets go; a left-handed
     * skeleton squints the other eye.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aimingArcherWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingArcherWinks(helper);
    }

    /**
     * A player drawing a bow closes the eye opposite the arm holding it for as long as the draw is
     * held, and opens it again on release: the left eye for a bow in a right-handed player's main
     * hand, the right eye for a bow in the off hand or a left-handed player's main hand.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aimingPlayerWinks(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.aimingPlayerWinks(helper);
    }

    /**
     * Server-reported anger survives renderer resets but ends with the entity or client level.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angerFollowsEntityLifetime(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angerFollowsEntityLifetime(helper);
    }

    /**
     * An attacking mob's pupils ease to red, stay red under a behavior, and ease back when it
     * stops; the server's anger report does the same, and a tracker built for a mob already
     * reported angry starts red.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angryMobsHaveRedPupils(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.angryMobsHaveRedPupils(helper);
    }

    /**
     * A creepy enderman's pupils swell and shrink around their size, keep pulsing under a behavior,
     * and settle when it calms down.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void creepyEndermanPulses(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.creepyEndermanPulses(helper);
    }

    /**
     * A tracked mob with no eyes is not an event target: heal and trade triggers no-op.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void eyelessTrackedMobIgnoresGameEvents(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.eyelessTrackedMobIgnoresGameEvents(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * {@code swirlOnHeal}, {@code swirlOnTrade}, and {@code growOnHitPercent} gate their respective
     * triggers.
     *
     * @param helper the game-test helper
     */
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

    /**
     * A heal swirl is rate-limited per mob: a second heal inside the cooldown is dropped even while
     * the mob is idle.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_healswirlisratelimited")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void healSwirlIsRateLimited(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.healSwirlIsRateLimited(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * Milking a cow, mooshroom, or goat with a bucket plays grow, and only while {@code growOnMilk}
     * is on.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "somegoogly_milkingplaysgrow")
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void milkingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.milkingPlaysGrow(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * "One at a time, non-interruptable": a trigger is dropped while another behavior plays,
     * allowed once it elapses.
     *
     * @param helper the game-test helper
     */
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

    /**
     * A goat lowering its head to ram squints, still plays behaviors while it does, and opens its
     * eyes again once the ram ends and its head comes back up.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void rammingGoatSquints(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.rammingGoatSquints(helper);
    }

    /**
     * The server counts a provoked neutral mob or a piglin with someone to be angry at as angry,
     * and nothing as angry while {@code angryEyes} is off.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void serverOnlyAngerIsShared(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.serverOnlyAngerIsShared(helper);
    }

    /**
     * Shearing a sheep plays grow, and only while {@code growOnShear} is on.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void shearingPlaysGrow(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.shearingPlaysGrow(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * A sleeping mob plays nothing: the admin trigger, heal, trade, affection, and ambient rolls
     * are all dropped until it wakes.
     *
     * @param helper the game-test helper
     */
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

    /**
     * A sleeping villager's eyelids close to a slit over its full-size eyes, stay closed until it
     * wakes, and open back out of sight; a tracker built for an already-sleeping villager starts
     * with them closed, and no behavior starts on the client while it sleeps.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void sleepingVillagerClosesLids(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.sleepingVillagerClosesLids(helper);
    }

    /**
     * A swelling creeper's pupils keep rattling around its eyes, and settle again once it shrinks
     * back; at rest they hang still.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void swellingCreeperRattles(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.swellingCreeperRattles(helper);
    }

    /**
     * Each ongoing behavior stays neutral while its server switch is off, and a sleeping mob still
     * plays no expression with its squint off.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void switchedOffOngoingBehaviorsStayNeutral(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.switchedOffOngoingBehaviorsStayNeutral(helper);
    }

    /**
     * A received expression survives first-render delay and render-cache replacement and expires
     * while offscreen.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void receivedExpressionsOutliveRenderTrackers(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.receivedExpressionsOutliveRenderTrackers(helper);
    }

    /**
     * Disabling the master switch suspends automatic reactions and ambient work but keeps tracked
     * mobs ready to resume.
     *
     * @param helper the game-test helper
     */
    @GameTest(
            template = TEMPLATE,
            timeoutTicks = 400,
            batch = "somegoogly_disabledeyessuspendautomaticbehaviors")
    public static void disabledEyesSuspendAutomaticBehaviors(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.disabledEyesSuspendAutomaticBehaviors(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * A completed trade swirls the villager's eyes through the loader's trade hook.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void completedTradeSwirlsEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.completedTradeSwirlsEyes(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * A heal that restores nothing plays no swirl and doesn't spend the cooldown.
     *
     * @param helper the game-test helper
     */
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

    /**
     * A player's real hit bulges the eyes of a mob or of another player.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void playerHitBulgesEyes(GameTestHelper helper) {
        BehaviorSchedulerGameTestsLogic.playerHitBulgesEyes(
                helper, helper.makeMockServerPlayerInLevel());
    }
}

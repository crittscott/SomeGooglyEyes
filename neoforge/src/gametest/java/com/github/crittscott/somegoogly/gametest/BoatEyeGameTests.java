package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Loader entry points for boat state, application, and ambient animation checks. */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BoatEyeGameTests {

    private static final String TEMPLATE = "empty";

    private BoatEyeGameTests() {}

    /**
     * Every wood's boat and chest boat starts without eyes and has a bundled definition; a bamboo
     * raft takes its eyes on its raft attachment and every other wood on its hull.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsBeginEyelessAndSelectGeometry(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsBeginEyelessAndSelectGeometry(helper);
    }

    /**
     * Boat eyes cross only with a partner their definition names; the bundled eyes, one on each
     * side of the hull, never do, nor does a lone eye.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsCrossOnlyWithConfiguredPartners(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsCrossOnlyWithConfiguredPartners(helper);
    }

    /**
     * A boat's pupils are simulated only while it is drawn.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsEvictIdleSimulations(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsEvictIdleSimulations(helper);
    }

    /**
     * Boat pupils fall toward world-down and react to the boat's movement and turning.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsFollowGravityAndOwnerMotion(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsFollowGravityAndOwnerMotion(helper);
    }

    /**
     * Optometrist shears take a boat's eyes as one Googly Eye that keeps their appearance, for one
     * durability, without opening a chest boat.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsHarvestOneEye(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHarvestOneEye(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * Each boat's pupils and expressions are its own, expressions follow world time without
     * catching up on missed ones, and turning ambient expressions off stops them but not the
     * pupils' physics.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsHaveIndependentAmbientAndPhysics(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHaveIndependentAmbientAndPhysics(helper);
    }

    /**
     * Giving a boat eyes in creative spends no Slimy Eye.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsHonorCreativeConsumption(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHonorCreativeConsumption(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * With the mod switched off, or with no boat definition loaded, a Slimy Eye leaves a boat to
     * its vanilla use and is not spent; plain shears never take a boat's eyes.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsHonorInteractionGates(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHonorInteractionGates(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * A Slimy Eye in either hand gives a boat or chest boat eyes with the eye's whole appearance
     * and is spent once; an eyed boat refuses another and keeps its vanilla use.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsReceiveAppearanceAndRefuseRestyling(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsReceiveAppearanceAndRefuseRestyling(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * Spectators can't give a boat eyes or take them.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsRefuseSpectatorMutation(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsRefuseSpectatorMutation(helper);
    }

    /**
     * A boat keeps its pupils while nothing about it changes and starts afresh when its appearance
     * or wood changes, it unloads, resources reload, or the world changes; an invisible boat, and
     * every boat while the mod is switched off, shows no eyes.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsReplaceAndClearSimulations(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsReplaceAndClearSimulations(helper);
    }

    /**
     * A boat takes eyes only when its definition is enabled and puts eyes on the boat's own
     * attachment: {@code raft} for bamboo, {@code hull} for other woods.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsRequireMatchingEnabledAttachments(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsRequireMatchingEnabledAttachments(helper);
    }

    /**
     * A boat's eyes, placement, and appearance survive saving and reach clients unchanged.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void boatsSaveAndSynchronizeSnapshots(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsSaveAndSynchronizeSnapshots(helper);
    }
}

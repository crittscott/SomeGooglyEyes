package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * NeoForge GameTest entry points for {@link HandItemEyeGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HandItemEyeGameTests {

    private static final String TEMPLATE = "empty";

    private HandItemEyeGameTests() {}

    /**
     * A held eye's pupil falls toward world-down whatever the camera angle or the item's display
     * scale, a new pupil starts already resting toward the ground, and an eye facing straight up
     * rests centered.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesFollowWorldGravityAcrossViews(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesFollowWorldGravityAcrossViews(helper);
    }

    /**
     * A held eye's pupil reacts to its holder walking, jumping, and turning, and a holder who
     * reappears far away does not jolt it.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesReactToHolderMotion(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesReactToHolderMotion(helper);
    }

    /**
     * A held eye keeps its pupil when the stack's count changes and starts a new one when its
     * appearance changes or eyes are shown again; plain heads, ordinary items, and empty hands have
     * none.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesReplaceContentsAndHonorGates(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesReplaceContentsAndHonorGates(helper);
    }

    /**
     * A holder that unloads drops both hands' eye state, unseen hands expire, and resource or world
     * resets clear it all.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesRetireUnloadedAndHiddenHolders(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesRetireUnloadedAndHiddenHolders(helper);
    }

    /**
     * Each holder and each hand has its own pupil and expression schedule, and held pupils use
     * world gravity.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesSeparateHoldersAndHands(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesSeparateHoldersAndHands(helper);
    }

    /**
     * Held eyes follow world time: pausing freezes their expressions, resuming continues them, and
     * turning ambient expressions off stops them while the pupils keep moving.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handEyesUseWorldClockAndPause(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handEyesUseWorldClockAndPause(helper);
    }

    /**
     * A held eyed head shows its mob's eyes in place, and both can cross.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void handHeadUsesConfiguredLayout(GameTestHelper helper) {
        HandItemEyeGameTestsLogic.handHeadUsesConfiguredLayout(helper);
    }
}

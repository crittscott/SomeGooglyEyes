package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * NeoForge GameTest entry points for {@link FramedEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FramedEyeGameTests {

    private static final String TEMPLATE = "empty";

    private FramedEyeGameTests() {}

    /**
     * Only a Googly Eye in a frame gets a moving pupil; a Slimy Eye, an ordinary item, and an empty
     * frame get none.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeFiltersItems(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeFiltersItems(helper);
    }

    /**
     * A framed eye's pupil falls toward the ground however the frame or the item in it is turned.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeFollowsMountedGravity(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeFollowsMountedGravity(helper);
    }

    /**
     * Expressions never overlap, even with the shortest ambient interval, and an eye seen again
     * after a long absence joins the expression now playing.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeHandlesShortIntervalsAndTimeJumps(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeHandlesShortIntervalsAndTimeJumps(helper);
    }

    /**
     * A framed eye stops expressing, even mid-expression, when ambient expressions are off, the
     * pool is empty, or the pool holds only expressions that need a second eye.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeHonorsAmbientSettings(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeHonorsAmbientSettings(helper);
    }

    /**
     * A lone eye skips expressions that need a partner and still plays the rest.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyePlaysSingleEyeExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyePlaysSingleEyeExpressions(helper);
    }

    /**
     * A player who starts watching a frame mid-expression sees the same expression at the same
     * point as everyone else.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeReconstructsExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeReconstructsExpressions(helper);
    }

    /**
     * Each expression ends fully, leaving the eye as it was.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeReleasesExpressionOverlays(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeReleasesExpressionOverlays(helper);
    }

    /**
     * Each frame keeps its own expression schedule, even when frames hold identical eyes.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedEyeUsesIndependentSchedules(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedEyeUsesIndependentSchedules(helper);
    }

    /**
     * A framed eyed head's two eyes can cross toward each other; a lone Googly Eye under the same
     * settings cannot.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadAllowsPairedExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadAllowsPairedExpressions(helper);
    }

    /**
     * A framed head's eyes follow what the frame now holds: a different species, eye arrangement,
     * or appearance gets a fresh layout, and a plain head or a loose eye shows nothing of the head
     * before it.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadInvalidatesChangedItems(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadInvalidatesChangedItems(helper);
    }

    /**
     * A player who starts watching a framed head mid-blink sees the same eyes blinking at the same
     * point as everyone else.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadReconstructsExpressions(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadReconstructsExpressions(helper);
    }

    /**
     * A framed eyed head shows its mob's eyes where they sit on the placed head, with its stored
     * appearance, and its pupils fall toward the ground.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void framedHeadUsesConfiguredLayout(GameTestHelper helper) {
        FramedEyeGameTestsLogic.framedHeadUsesConfiguredLayout(helper);
    }
}

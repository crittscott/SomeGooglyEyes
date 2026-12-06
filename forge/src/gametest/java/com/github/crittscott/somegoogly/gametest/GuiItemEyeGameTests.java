package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Forge GameTest entry points for {@link GuiItemEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GuiItemEyeGameTests {

    private static final String TEMPLATE = "empty";

    private GuiItemEyeGameTests() {}

    /**
     * Inventory icons keep their own clock, so their expressions continue while the world is
     * paused.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesAdvanceWithoutWorldTicks(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesAdvanceWithoutWorldTicks(helper);
    }

    /**
     * Only eye items get animated icons, and hiding eyes discards icon state, so showing them again
     * starts fresh.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesHonorEligibilityAndSwitch(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesHonorEligibilityAndSwitch(helper);
    }

    /**
     * A slot keeps its eye's simulation when the stack is copied or its count changes, and the
     * pupil falls toward screen-down.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesKeepPresentationIdentity(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesKeepPresentationIdentity(helper);
    }

    /**
     * A changed appearance gives a slot's eye a new simulation with the new look.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesReplaceChangedContents(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesReplaceChangedContents(helper);
    }

    /**
     * Closing a screen frees its icons' state, the hotbar's icons keep theirs, and icons out of
     * view expire.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesRetireClosedAndHiddenViews(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesRetireClosedAndHiddenViews(helper);
    }

    /**
     * Each slot and the carried stack animate on their own.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesSeparateSlotsAndCursor(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesSeparateSlotsAndCursor(helper);
    }

    /**
     * An eyed head in the inventory shows its mob's eyes in place, and both eyes can blink and
     * cross, independent of the same head in a frame.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiHeadUsesConfiguredLayout(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiHeadUsesConfiguredLayout(helper);
    }

    /**
     * Eyed items drawn in nested contexts each keep their own selection and animation.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nestedDrawContextsRestoreOuterSelection(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.nestedDrawContextsRestoreOuterSelection(helper);
    }
}

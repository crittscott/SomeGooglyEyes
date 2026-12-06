package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link GuiItemEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class GuiItemEyeGameTests implements FabricGameTest {
    /** Creates the gui item eye game tests. */
    public GuiItemEyeGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that GUI eyes advance without world ticks.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesAdvanceWithoutWorldTicks(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesAdvanceWithoutWorldTicks(helper);
    }

    /**
     * Checks that GUI eyes honor eligibility and the switch.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesHonorEligibilityAndSwitch(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesHonorEligibilityAndSwitch(helper);
    }

    /**
     * Checks that GUI eyes keep presentation identity.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesKeepPresentationIdentity(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesKeepPresentationIdentity(helper);
    }

    /**
     * Checks that GUI eyes replace changed contents.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesReplaceChangedContents(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesReplaceChangedContents(helper);
    }

    /**
     * Checks that GUI eyes retire closed and hidden views.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesRetireClosedAndHiddenViews(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesRetireClosedAndHiddenViews(helper);
    }

    /**
     * Checks that GUI eyes separate slots and cursor.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiEyesSeparateSlotsAndCursor(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiEyesSeparateSlotsAndCursor(helper);
    }

    /**
     * Checks that a GUI head uses its configured layout.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void guiHeadUsesConfiguredLayout(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.guiHeadUsesConfiguredLayout(helper);
    }

    /**
     * Checks that nested draw contexts restore outer selection.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE)
    public static void nestedDrawContextsRestoreOuterSelection(GameTestHelper helper) {
        GuiItemEyeGameTestsLogic.nestedDrawContextsRestoreOuterSelection(helper);
    }
}

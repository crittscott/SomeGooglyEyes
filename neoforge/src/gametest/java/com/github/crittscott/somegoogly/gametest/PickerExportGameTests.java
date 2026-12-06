package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * NeoForge GameTest entry points for {@link PickerExportGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PickerExportGameTests {

    private static final String TEMPLATE = "empty";

    private PickerExportGameTests() {}

    /**
     * The written form pins values that equal their defaults rather than eliding them, so a file's
     * meaning can't drift with the code.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void canonicalJsonWritesDefaultValuedFields(GameTestHelper helper) {
        PickerExportGameTestsLogic.canonicalJsonWritesDefaultValuedFields(helper);
    }

    /**
     * Drafts retain independent edits for each species and life stage.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void draftsRetainSpeciesAndAge(GameTestHelper helper) {
        PickerExportGameTestsLogic.draftsRetainSpeciesAndAge(helper);
    }

    /**
     * Export-all can replace both ages and preserve an empty disabled bucket; a newly configured
     * species needs no prior definition.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportOverlayCombinesDraftAges(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportOverlayCombinesDraftAges(helper);
    }

    /**
     * Both export paths preserve untouched life stages.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportOverlayPreservesOtherAges(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportOverlayPreservesOtherAges(helper);
    }

    /**
     * The client's pre-send size check.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportPacketRefusesOversizedConfig(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportPacketRefusesOversizedConfig(helper);
    }

    /**
     * A well-formed config that simply carries no eyes is refused by the usable-eyes check.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsConfigWithNoUsableEyes(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsConfigWithNoUsableEyes(helper);
    }

    /**
     * An empty compound is missing required fields, so it never reaches the usable-eyes check.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsEmptyPayloadAsMalformed(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsEmptyPayloadAsMalformed(helper);
    }

    /**
     * Export refuses the ender dragon.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsEnderDragon(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsEnderDragon(helper);
    }

    /**
     * {@code RuntimeConfig.CODEC}'s fields are required, so a wrong-typed field is a decode failure
     * rather than something DFU swallows into a default, and the service refuses the payload as
     * malformed.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsGarbageTypedField(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsGarbageTypedField(helper);
    }

    /**
     * Export refuses an entity type the server does not know.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsUnknownEntityType(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsUnknownEntityType(helper);
    }

    /**
     * Export refuses geometry outside the validator's limits, such as a non-finite position.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsUnsafeNumericConfig(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsUnsafeNumericConfig(helper);
    }

    /**
     * An export that would push the whole definition set over the sync limits is refused before it
     * is written.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsWhatTheSyncCouldNotCarry(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsWhatTheSyncCouldNotCarry(helper);
    }
}

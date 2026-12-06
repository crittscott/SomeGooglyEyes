package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link PickerExportGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class PickerExportGameTests implements FabricGameTest {
    /** Creates the picker export game tests. */
    public PickerExportGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that canonical JSON writes default-valued fields.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void canonicalJsonWritesDefaultValuedFields(GameTestHelper helper) {
        PickerExportGameTestsLogic.canonicalJsonWritesDefaultValuedFields(helper);
    }

    /**
     * Checks that drafts retain species and age.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void draftsRetainSpeciesAndAge(GameTestHelper helper) {
        PickerExportGameTestsLogic.draftsRetainSpeciesAndAge(helper);
    }

    /**
     * Checks that export overlay combines draft ages.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportOverlayCombinesDraftAges(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportOverlayCombinesDraftAges(helper);
    }

    /**
     * Checks that export overlay preserves other ages.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportOverlayPreservesOtherAges(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportOverlayPreservesOtherAges(helper);
    }

    /**
     * Checks that the export packet refuses an oversized config.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportPacketRefusesOversizedConfig(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportPacketRefusesOversizedConfig(helper);
    }

    /**
     * Checks that export rejects a config with no usable eyes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsConfigWithNoUsableEyes(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsConfigWithNoUsableEyes(helper);
    }

    /**
     * Checks that export rejects an empty payload as malformed.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsEmptyPayloadAsMalformed(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsEmptyPayloadAsMalformed(helper);
    }

    /**
     * Checks that export rejects the ender dragon.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsEnderDragon(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsEnderDragon(helper);
    }

    /**
     * Checks that export rejects a garbage-typed field.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsGarbageTypedField(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsGarbageTypedField(helper);
    }

    /**
     * Checks that export rejects an unknown entity type.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsUnknownEntityType(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsUnknownEntityType(helper);
    }

    /**
     * Checks that export rejects an unsafe numeric config.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsUnsafeNumericConfig(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsUnsafeNumericConfig(helper);
    }

    /**
     * Checks that export rejects what the sync could not carry.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void exportRejectsWhatTheSyncCouldNotCarry(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsWhatTheSyncCouldNotCarry(helper);
    }
}

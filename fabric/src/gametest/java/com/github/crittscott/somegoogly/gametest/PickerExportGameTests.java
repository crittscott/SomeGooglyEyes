package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link PickerExportGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class PickerExportGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the picker export game tests. */
    public PickerExportGameTests() {}

    /**
     * Checks that canonical JSON writes default-valued fields.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void canonicalJsonWritesDefaultValuedFields(GameTestHelper helper) {
        PickerExportGameTestsLogic.canonicalJsonWritesDefaultValuedFields(helper);
    }

    /**
     * Checks that drafts retain species and age.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void draftsRetainSpeciesAndAge(GameTestHelper helper) {
        PickerExportGameTestsLogic.draftsRetainSpeciesAndAge(helper);
    }

    /**
     * Checks that export overlay combines draft ages.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportOverlayCombinesDraftAges(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportOverlayCombinesDraftAges(helper);
    }

    /**
     * Checks that export overlay preserves other ages.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportOverlayPreservesOtherAges(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportOverlayPreservesOtherAges(helper);
    }

    /**
     * Checks that the export packet refuses an oversized config.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportPacketRefusesOversizedConfig(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportPacketRefusesOversizedConfig(helper);
    }

    /**
     * Checks that export rejects a config with no usable eyes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsConfigWithNoUsableEyes(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsConfigWithNoUsableEyes(helper);
    }

    /**
     * Checks that export rejects an empty payload as malformed.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsEmptyPayloadAsMalformed(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsEmptyPayloadAsMalformed(helper);
    }

    /**
     * Checks that export rejects the ender dragon.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsEnderDragon(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsEnderDragon(helper);
    }

    /**
     * Checks that export rejects a garbage-typed field.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsGarbageTypedField(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsGarbageTypedField(helper);
    }

    /**
     * Checks that export rejects an unknown entity type.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsUnknownEntityType(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsUnknownEntityType(helper);
    }

    /**
     * Checks that export rejects an unsafe numeric config.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsUnsafeNumericConfig(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsUnsafeNumericConfig(helper);
    }

    /**
     * Checks that export rejects what the sync could not carry.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void exportRejectsWhatTheSyncCouldNotCarry(GameTestHelper helper) {
        PickerExportGameTestsLogic.exportRejectsWhatTheSyncCouldNotCarry(helper);
    }
}

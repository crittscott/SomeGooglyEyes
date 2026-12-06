package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entry points for {@link SerializationGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class SerializationGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that network protocol IDs are unique.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void networkProtocolIdsAreUnique(GameTestHelper helper) {
        SerializationGameTestsLogic.networkProtocolIdsAreUnique(helper);
    }

    /**
     * Checks that sparse appearance-override NBT round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void appearanceOverrideSparseNbtRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.appearanceOverrideSparseNbtRoundTrips(helper);
    }

    /**
     * Checks that behavior trigger packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void behaviorTriggerPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.behaviorTriggerPacketRoundTrips(helper);
    }

    /**
     * Checks that anger packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void angerPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.angerPacketRoundTrips(helper);
    }

    /**
     * Checks that config sync packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void configSyncPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.configSyncPacketRoundTrips(helper);
    }

    /**
     * Checks that config sync rejects oversized and unsafe payloads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void configSyncRejectsOversizedAndUnsafePayloads(GameTestHelper helper) {
        SerializationGameTestsLogic.configSyncRejectsOversizedAndUnsafePayloads(helper);
    }

    /**
     * Checks that an eye color rejects the wrong channel count.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyeColorRejectsWrongChannelCount(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeColorRejectsWrongChannelCount(helper);
    }

    /**
     * Checks that an eye color rejects out-of-range channels.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyeColorRejectsOutOfRangeChannels(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeColorRejectsOutOfRangeChannels(helper);
    }

    /**
     * Checks that the eye definition codec round-trips every field.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyeDefinitionCodecRoundTripsEveryField(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeDefinitionCodecRoundTripsEveryField(helper);
    }

    /**
     * Checks that eye fields serialize at float precision.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyeFieldsSerializeAtFloatPrecision(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeFieldsSerializeAtFloatPrecision(helper);
    }

    /**
     * Checks that picker export packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void pickerExportPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.pickerExportPacketRoundTrips(helper);
    }

    /**
     * Checks that picker freeze packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void pickerFreezePacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.pickerFreezePacketRoundTrips(helper);
    }

    /**
     * Checks that eye state packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyeStatePacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeStatePacketRoundTrips(helper);
    }

    /**
     * Checks that the eye state packet rejects non-finite values.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void eyeStatePacketRejectsNonFiniteValues(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeStatePacketRejectsNonFiniteValues(helper);
    }

    /**
     * Checks that picker numbers ignore the computer's language.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void pickerNumbersIgnoreTheComputersLanguage(GameTestHelper helper) {
        SerializationGameTestsLogic.pickerNumbersIgnoreTheComputersLanguage(helper);
    }

    /**
     * Checks that settings packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 40)
    public void settingsPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.settingsPacketRoundTrips(helper);
    }

    /** Creates the serialization game tests. */
    public SerializationGameTests() {}
}

package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.eye.behavior.EyeBehavior;
import com.github.crittscott.somegoogly.network.EyeBehaviorTriggerPacket;
import com.github.crittscott.somegoogly.network.Payload;
import com.github.crittscott.somegoogly.platform.fabric.NetworkingImpl;
import com.github.crittscott.somegoogly.platform.fabric.NetworkingImpl.FabricPayload;

import io.netty.buffer.Unpooled;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Fabric GameTest entry points for {@link SerializationGameTestsLogic}; see that class for the
 * actual assertions.
 */
public final class SerializationGameTests implements FabricGameTest {

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that network protocol IDs are unique.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void networkProtocolIdsAreUnique(GameTestHelper helper) {
        for (Payload.Clientbound<?> payload : Payload.CLIENTBOUND) {
            helper.assertTrue(
                    NetworkingImpl.type(payload.id()).getId().equals(payload.id()),
                    "each clientbound Fabric type must use its shared payload id");
        }
        for (Payload.Serverbound<?> payload : Payload.SERVERBOUND) {
            helper.assertTrue(
                    NetworkingImpl.type(payload.id()).getId().equals(payload.id()),
                    "each serverbound Fabric type must use its shared payload id");
        }
        SerializationGameTestsLogic.networkProtocolIdsAreUnique(helper);
    }

    /**
     * Checks that sparse appearance-override NBT round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void appearanceOverrideSparseNbtRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.appearanceOverrideSparseNbtRoundTrips(helper);
    }

    /**
     * Checks that behavior trigger packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void behaviorTriggerPacketRoundTrips(GameTestHelper helper) {
        for (EyeBehavior behavior : EyeBehavior.values()) {
            EyeBehaviorTriggerPacket body =
                    new EyeBehaviorTriggerPacket(
                            7, EyeBehaviorTriggerPacket.Target.ENTITY, behavior, 12345L, 3);
            FabricPayload packet = new FabricPayload(body);
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                packet.write(buffer);
                FabricPayload decoded = packet.getType().read(buffer);
                helper.assertTrue(
                        decoded.body().equals(body) && decoded.getType() == packet.getType(),
                        "Fabric's typed adapter must preserve the shared body and registered type");
            } finally {
                buffer.release();
            }
        }
        SerializationGameTestsLogic.behaviorTriggerPacketRoundTrips(helper);
    }

    /**
     * Checks that picker numbers ignore the computer's language.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void pickerNumbersIgnoreTheComputersLanguage(GameTestHelper helper) {
        SerializationGameTestsLogic.pickerNumbersIgnoreTheComputersLanguage(helper);
    }

    /**
     * Checks that anger packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void angerPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.angerPacketRoundTrips(helper);
    }

    /**
     * Checks that settings packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void settingsPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.settingsPacketRoundTrips(helper);
    }

    /**
     * Checks that config sync packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void configSyncPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.configSyncPacketRoundTrips(helper);
    }

    /**
     * Checks that config sync rejects oversized and unsafe payloads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void configSyncRejectsOversizedAndUnsafePayloads(GameTestHelper helper) {
        SerializationGameTestsLogic.configSyncRejectsOversizedAndUnsafePayloads(helper);
    }

    /**
     * Checks that an eye color rejects the wrong channel count.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyeColorRejectsWrongChannelCount(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeColorRejectsWrongChannelCount(helper);
    }

    /**
     * Checks that an eye color rejects out-of-range channels.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyeColorRejectsOutOfRangeChannels(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeColorRejectsOutOfRangeChannels(helper);
    }

    /**
     * Checks that the eye definition codec round-trips every field.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyeDefinitionCodecRoundTripsEveryField(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeDefinitionCodecRoundTripsEveryField(helper);
    }

    /**
     * Checks that eye fields serialize at float precision.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyeFieldsSerializeAtFloatPrecision(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeFieldsSerializeAtFloatPrecision(helper);
    }

    /**
     * Checks that picker export packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void pickerExportPacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.pickerExportPacketRoundTrips(helper);
    }

    /**
     * Checks that picker freeze packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void pickerFreezePacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.pickerFreezePacketRoundTrips(helper);
    }

    /**
     * Checks that eye state packet round-trips.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyeStatePacketRoundTrips(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeStatePacketRoundTrips(helper);
    }

    /**
     * Checks that the eye state packet rejects non-finite values.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void eyeStatePacketRejectsNonFiniteValues(GameTestHelper helper) {
        SerializationGameTestsLogic.eyeStatePacketRejectsNonFiniteValues(helper);
    }
}

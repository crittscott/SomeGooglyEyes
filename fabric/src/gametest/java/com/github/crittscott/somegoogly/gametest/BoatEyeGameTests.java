package com.github.crittscott.somegoogly.gametest;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Loader entry points for boat state, application, and ambient animation checks. */
public final class BoatEyeGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /**
     * Checks that boats begin eyeless and select geometry.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsBeginEyelessAndSelectGeometry(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsBeginEyelessAndSelectGeometry(helper);
    }

    /**
     * Checks that boats cross only with configured partners.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsCrossOnlyWithConfiguredPartners(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsCrossOnlyWithConfiguredPartners(helper);
    }

    /**
     * Checks that boats evict idle simulations.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsEvictIdleSimulations(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsEvictIdleSimulations(helper);
    }

    /**
     * Checks that boats follow gravity and owner motion.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsFollowGravityAndOwnerMotion(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsFollowGravityAndOwnerMotion(helper);
    }

    /**
     * Checks that boats harvest one eye.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsHarvestOneEye(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHarvestOneEye(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that boats have independent ambient and physics.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsHaveIndependentAmbientAndPhysics(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHaveIndependentAmbientAndPhysics(helper);
    }

    /**
     * Checks that boats honor creative consumption.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsHonorCreativeConsumption(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHonorCreativeConsumption(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that boats honor interaction gates.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsHonorInteractionGates(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsHonorInteractionGates(helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that boats receive appearance and refuse restyling.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsReceiveAppearanceAndRefuseRestyling(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsReceiveAppearanceAndRefuseRestyling(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that boats refuse spectator mutation.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsRefuseSpectatorMutation(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsRefuseSpectatorMutation(helper);
    }

    /**
     * Checks that boats replace and clear simulations.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsReplaceAndClearSimulations(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsReplaceAndClearSimulations(helper);
    }

    /**
     * Checks that boats require matching enabled attachments.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsRequireMatchingEnabledAttachments(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsRequireMatchingEnabledAttachments(helper);
    }

    /**
     * Checks that boats save and synchronize snapshots.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 100)
    public void boatsSaveAndSynchronizeSnapshots(GameTestHelper helper) {
        BoatEyeGameTestsLogic.boatsSaveAndSynchronizeSnapshots(helper);
    }

    /** Creates the boat eye game tests. */
    public BoatEyeGameTests() {}
}

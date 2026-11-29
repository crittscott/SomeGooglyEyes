package com.github.crittscott.somegoogly.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Forge GameTest entry points for {@link HeldEyeGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class HeldEyeGameTests {

    private HeldEyeGameTests() {}

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void heldEyeBulgesWhenHurt(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeBulgesWhenHurt(helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void heldEyeHonorsServerSettings(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeHonorsServerSettings(
                helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void heldEyePlaysIdleBehaviors(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyePlaysIdleBehaviors(
                helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void heldEyeResetsWhenPutAway(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeResetsWhenPutAway(
                helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void heldEyeSwirlsWhenHealed(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeSwirlsWhenHealed(helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void heldEyeWinksAlone(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeWinksAlone(helper, helper.makeMockServerPlayerInLevel());
    }
}

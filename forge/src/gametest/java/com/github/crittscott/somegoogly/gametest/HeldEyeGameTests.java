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
    /**
     * A held eye bulges when its holder takes non-player damage, visibly to other viewers too.
     *
     * @param helper the game-test helper
     */
    @SuppressWarnings("removal")
    public static void heldEyeBulgesWhenHurt(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeBulgesWhenHurt(helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    /**
     * A held eye skips hit growth and heal swirl while the server switches them off.
     *
     * @param helper the game-test helper
     */
    @SuppressWarnings("removal")
    public static void heldEyeHonorsServerSettings(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeHonorsServerSettings(
                helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    /**
     * A held eye keeps a stable ambient blink on the same pupil.
     *
     * @param helper the game-test helper
     */
    @SuppressWarnings("removal")
    public static void heldEyePlaysIdleBehaviors(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyePlaysIdleBehaviors(
                helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    /**
     * Putting a held eye away retires its hand simulation and received reaction.
     *
     * @param helper the game-test helper
     */
    @SuppressWarnings("removal")
    public static void heldEyeResetsWhenPutAway(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeResetsWhenPutAway(
                helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    /**
     * A held eye swirls when its holder heals, but not again within the heal cooldown.
     *
     * @param helper the game-test helper
     */
    @SuppressWarnings("removal")
    public static void heldEyeSwirlsWhenHealed(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeSwirlsWhenHealed(helper, helper.makeMockServerPlayerInLevel());
    }

    // Forge 1.21.11 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    /**
     * A single held eye blinks closed and never selects the paired cross-eye expression.
     *
     * @param helper the game-test helper
     */
    @SuppressWarnings("removal")
    public static void heldEyeWinksAlone(GameTestHelper helper) {
        HeldEyeGameTestsLogic.heldEyeWinksAlone(helper, helper.makeMockServerPlayerInLevel());
    }
}

package com.github.crittscott.somegoogly.gametest;

import com.mojang.authlib.GameProfile;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.listener.EventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Forge GameTest entry points for {@link PickerAuthGameTestsLogic}; see that class for the actual
 * assertions.
 */
public final class PickerAuthGameTests {

    private PickerAuthGameTests() {}

    /**
     * An accepted distant spawn does not require immediate UUID lookup visibility.
     *
     * @param helper the game-test helper
     */
    public static void bulkSpawnContinuesBeyondNearbyChunks(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.bulkSpawnContinuesBeyondNearbyChunks(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    private static void checkRiderInsertion(GameTestHelper helper, boolean refuseLast) {
        List<Entity> members = new ArrayList<>();
        Consumer<MobSpawnEvent.FinalizeSpawn> riders =
                event -> {
                    if (event.getEntity().getType() == EntityTypes.COW && members.isEmpty()) {
                        PickerSpawnServiceGameTestsLogic.addCommandRiders(
                                helper, event.getEntity(), members);
                    }
                };
        Predicate<EntityJoinLevelEvent> refusal =
                event -> refuseLast && members.size() == 3 && event.getEntity() == members.get(2);
        EventListener riderListener = MobSpawnEvent.FinalizeSpawn.BUS.addListener(riders);
        EventListener refusalListener = EntityJoinLevelEvent.BUS.addListener(refusal);
        try {
            PickerSpawnServiceGameTestsLogic.bulkSpawnRiderInsertion(
                    helper, SomeGooglyGameTests.survivalPlayer(helper), members, refuseLast);
        } finally {
            EntityJoinLevelEvent.BUS.removeListener(refusalListener);
            MobSpawnEvent.FinalizeSpawn.BUS.removeListener(riderListener);
        }
    }

    /**
     * Extended entity targeting stops at blocks.
     *
     * @param helper the game-test helper
     */
    public static void entityTargetingStopsAtWalls(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.entityTargetingStopsAtWalls(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * The picker verbs reach an operator in any game mode, so tab completion doesn't go stale on
     * {@code /gamemode}, and refuse at execution outside creative with a failure result.
     *
     * @param helper the game-test helper
     */
    public static void pickerCommandsFailForSurvivalOperators(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player =
                new ServerPlayer(
                        level.getServer(),
                        level,
                        new GameProfile(UUID.randomUUID(), "survival_op"),
                        ClientInformation.createDefault()) {
                    @Override
                    public boolean isCreative() {
                        return false;
                    }
                };
        PickerAuthGameTestsLogic.pickerCommandsFailForSurvivalOperators(helper, player);
    }

    /**
     * A sender gets at most one picker request per tick, and clearing its record resets the limit.
     *
     * @param helper the game-test helper
     */
    // Forge 26.3 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void pickerRequestsThrottlePerTick(GameTestHelper helper) {
        PickerAuthGameTestsLogic.pickerRequestsThrottlePerTick(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * A bulk spawn whose spawn finalization a Forge listener cancels leaves no terrain behind.
     *
     * @param helper the game-test helper
     */
    public static void refusedFinalizationLeavesTerrain(GameTestHelper helper) {
        int[] refused = {0};
        Consumer<MobSpawnEvent.FinalizeSpawn> refusal =
                event -> {
                    refused[0]++;
                    event.setSpawnCancelled(true);
                };
        EventListener listener = MobSpawnEvent.FinalizeSpawn.BUS.addListener(refusal);
        try {
            PickerSpawnServiceGameTestsLogic.refusedBulkSpawnLeavesTerrain(
                    helper, SomeGooglyGameTests.survivalPlayer(helper));
            helper.assertTrue(
                    refused[0] == 2,
                    Component.literal(
                            "both the land and water candidate reach the refusing listener"));
            helper.succeed();
        } finally {
            MobSpawnEvent.FinalizeSpawn.BUS.removeListener(listener);
        }
    }

    /**
     * A bulk spawn whose level insertion a Forge listener cancels leaves no terrain behind.
     *
     * @param helper the game-test helper
     */
    public static void refusedInsertionLeavesTerrain(GameTestHelper helper) {
        int[] refused = {0};
        Predicate<EntityJoinLevelEvent> refusal =
                event -> {
                    if (event.getEntity().getType() == EntityTypes.COW
                            || event.getEntity().getType() == EntityTypes.SQUID) {
                        refused[0]++;
                        return true;
                    }
                    return false;
                };
        EventListener listener = EntityJoinLevelEvent.BUS.addListener(refusal);
        try {
            PickerSpawnServiceGameTestsLogic.refusedBulkSpawnLeavesTerrain(
                    helper, SomeGooglyGameTests.survivalPlayer(helper));
            helper.assertTrue(
                    refused[0] == 2,
                    Component.literal(
                            "both the land and water candidate reach the refusing listener"));
            helper.succeed();
        } finally {
            EntityJoinLevelEvent.BUS.removeListener(listener);
        }
    }

    /**
     * Refused rider leaves terrain.
     *
     * @param helper the game-test helper
     */
    public static void refusedRiderLeavesTerrain(GameTestHelper helper) {
        checkRiderInsertion(helper, true);
        helper.succeed();
    }

    /**
     * Rider chain survives insertion.
     *
     * @param helper the game-test helper
     */
    public static void riderChainSurvivesInsertion(GameTestHelper helper) {
        checkRiderInsertion(helper, false);
        helper.succeed();
    }

    /**
     * {@code allowSpawnAll} arms a server-wide cooldown; a second call inside the window is
     * refused.
     *
     * @param helper the game-test helper
     */
    public static void spawnAllHasAServerWideCooldown(GameTestHelper helper) {
        PickerAuthGameTestsLogic.spawnAllHasAServerWideCooldown(helper);
    }
}

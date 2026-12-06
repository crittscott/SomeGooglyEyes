package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.function.Consumer;

/** Forge GameTest entry points for the shared core and picker-spawn assertions. */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
public final class SomeGooglyGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    private SomeGooglyGameTests() {}

    /**
     * A survival-mode server player for tests whose item and interaction paths run server-side.
     * Forge's {@code makeMockPlayer} is not a {@code ServerPlayer}, so those paths need the
     * in-level mock instead.
     *
     * @param helper the GameTest helper whose level the player is made in
     * @return Forge's shared fake player for that level
     */
    // Forge 1.21.1 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    static ServerPlayer survivalPlayer(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    /**
     * A command-spawned mob finishes its normal spawn before the picker freezes, persists, and
     * turns it.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void commandSpawnFinalizesBeforeApplyingPickerState(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.commandSpawnFinalizesBeforeApplyingPickerState(helper);
    }

    /**
     * {@code /sg spawn} and {@code /sg spawnall} refuse the ender dragon, players, and
     * config-excluded types, and {@code /sg spawn} suggests only types it accepts.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void spawnCommandsRefuseDragonPlayersAndExcludedTypes(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.spawnCommandsRefuseDragonPlayersAndExcludedTypes(helper);
    }

    /**
     * Exercises Forge's native entity persistent compound through an entity save/load cycle. In
     * game: see {@link SomeGooglyGameTestsLogic#entityPersistentDataSurvivesSaveLoad}.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void forgeEntityPersistentDataSurvivesSaveLoad(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.entityPersistentDataSurvivesSaveLoad(helper, "Forge");
    }

    /**
     * A mob Minecraft converts into another keeps its eye state.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void conversionKeepsEyeState(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.conversionKeepsEyeState(helper);
    }

    /**
     * A Googly Eye stack carries its appearance.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void googlyEyeItemStoresAppearanceOverride(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.googlyEyeItemStoresAppearanceOverride(helper);
    }

    /**
     * Optometrist goes only on shears and is treasure-only.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void optometristAcceptsOnlyShears(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.optometristAcceptsOnlyShears(helper);
    }

    /**
     * Only a qualifying kill harvests.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void deathHarvestRejectsNonqualifyingKills(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.deathHarvestRejectsNonqualifyingKills(
                helper, survivalPlayer(helper));
    }

    /**
     * A mob lightning turns into another keeps its eye state.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void lightningConversionKeepsEyeState(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.lightningConversionKeepsEyeState(helper);
    }

    /**
     * A real shears kill harvests through each loader's own death path, and a baby harvests like an
     * adult though it drops no loot of its own.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    // Forge 1.21.1 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void realShearsKillsHarvestAnEye(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.realShearsKillsHarvestAnEye(
                helper, helper.makeMockServerPlayerInLevel());
    }

    /**
     * Forge's clone event; see the shared test for the End-exit and death steps.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nativePlayerCopiesKeepEyesOnlyWhileAlive(GameTestHelper helper) {
        LoaderInteractionGameTestsLogic.playerCopiesKeepEyesOnlyWhileAlive(
                helper,
                survivalPlayer(helper),
                (original, replacement, alive) ->
                        MinecraftForge.EVENT_BUS.post(
                                new PlayerEvent.Clone(replacement, original, !alive)));
    }

    /**
     * Forge's interaction events, allowed and refused by a temporary highest-priority listener that
     * cancels them as a protection mod would; see the shared test for the in-game steps.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nativeUseHooksHonorResults(GameTestHelper helper) {
        LoaderInteractionGameTestsLogic.useHooksHonorResults(
                helper,
                survivalPlayer(helper),
                (player, target, hit, refused) -> {
                    Consumer<PlayerInteractEvent> refusal =
                            event -> {
                                if (event.getEntity() == player) {
                                    event.setCanceled(true);
                                }
                            };
                    if (refused) {
                        MinecraftForge.EVENT_BUS.addListener(
                                EventPriority.HIGHEST, false, PlayerInteractEvent.class, refusal);
                    }
                    try {
                        PlayerInteractEvent event =
                                hit != null
                                        ? new PlayerInteractEvent.RightClickBlock(
                                                player,
                                                InteractionHand.MAIN_HAND,
                                                hit.getBlockPos(),
                                                hit)
                                        : target == null
                                                ? new PlayerInteractEvent.RightClickItem(
                                                        player, InteractionHand.MAIN_HAND)
                                                : target instanceof ArmorStand
                                                        ? new PlayerInteractEvent
                                                                .EntityInteractSpecific(
                                                                player,
                                                                InteractionHand.MAIN_HAND,
                                                                target,
                                                                Vec3.ZERO)
                                                        : new PlayerInteractEvent.EntityInteract(
                                                                player,
                                                                InteractionHand.MAIN_HAND,
                                                                target);
                        MinecraftForge.EVENT_BUS.post(event);
                        return event.isCanceled()
                                ? event.getCancellationResult()
                                : InteractionResult.PASS;
                    } finally {
                        if (refused) {
                            MinecraftForge.EVENT_BUS.unregister(refusal);
                        }
                    }
                },
                true);
    }
}

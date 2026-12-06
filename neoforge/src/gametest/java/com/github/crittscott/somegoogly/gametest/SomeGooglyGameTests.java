package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** NeoForge GameTest entry points for the shared core and picker-spawn assertions. */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SomeGooglyGameTests {

    private static final String TEMPLATE = "empty";

    private SomeGooglyGameTests() {}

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
     * Exercises NeoForge's native entity persistent compound through an entity save/load cycle. In
     * game: see {@link SomeGooglyGameTestsLogic#entityPersistentDataSurvivesSaveLoad}.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void neoForgeEntityPersistentDataSurvivesSaveLoad(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.entityPersistentDataSurvivesSaveLoad(helper, "NeoForge");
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
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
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
    public static void realShearsKillsHarvestAnEye(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.realShearsKillsHarvestAnEye(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * NeoForge's clone event; see the shared test for the End-exit and death steps.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nativePlayerCopiesKeepEyesOnlyWhileAlive(GameTestHelper helper) {
        LoaderInteractionGameTestsLogic.playerCopiesKeepEyesOnlyWhileAlive(
                helper,
                FakePlayerFactory.getMinecraft(helper.getLevel()),
                (original, replacement, alive) ->
                        NeoForge.EVENT_BUS.post(
                                new PlayerEvent.Clone(replacement, original, !alive)));
    }

    /**
     * NeoForge's interaction events, allowed and refused by a temporary highest-priority listener
     * that cancels them as a protection mod would; see the shared test for the in-game steps.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nativeUseHooksHonorResults(GameTestHelper helper) {
        LoaderInteractionGameTestsLogic.useHooksHonorResults(
                helper,
                FakePlayerFactory.getMinecraft(helper.getLevel()),
                (player, target, hit, refused) -> {
                    if (hit != null) {
                        var event =
                                new PlayerInteractEvent.RightClickBlock(
                                        player, InteractionHand.MAIN_HAND, hit.getBlockPos(), hit);
                        post(
                                PlayerInteractEvent.RightClickBlock.class,
                                event,
                                refused,
                                e -> e.setCanceled(true));
                        return event.isCanceled()
                                ? event.getCancellationResult()
                                : InteractionResult.PASS;
                    }
                    if (target instanceof ArmorStand) {
                        var event =
                                new PlayerInteractEvent.EntityInteractSpecific(
                                        player, InteractionHand.MAIN_HAND, target, Vec3.ZERO);
                        post(
                                PlayerInteractEvent.EntityInteractSpecific.class,
                                event,
                                refused,
                                e -> e.setCanceled(true));
                        return event.isCanceled()
                                ? event.getCancellationResult()
                                : InteractionResult.PASS;
                    }
                    if (target != null) {
                        var event =
                                new PlayerInteractEvent.EntityInteract(
                                        player, InteractionHand.MAIN_HAND, target);
                        post(
                                PlayerInteractEvent.EntityInteract.class,
                                event,
                                refused,
                                e -> e.setCanceled(true));
                        return event.isCanceled()
                                ? event.getCancellationResult()
                                : InteractionResult.PASS;
                    }
                    var event =
                            new PlayerInteractEvent.RightClickItem(
                                    player, InteractionHand.MAIN_HAND);
                    post(
                            PlayerInteractEvent.RightClickItem.class,
                            event,
                            refused,
                            e -> e.setCanceled(true));
                    return event.isCanceled()
                            ? event.getCancellationResult()
                            : InteractionResult.PASS;
                },
                true);
    }

    /**
     * Post {@code event}; with {@code refused}, a temporary highest-priority listener for its own
     * type applies {@code refusal} first, as a protection mod would.
     */
    private static <T extends PlayerInteractEvent> void post(
            Class<T> type, T event, boolean refused, Consumer<T> refusal) {
        Consumer<T> listener =
                posted -> {
                    if (posted == event) {
                        refusal.accept(posted);
                    }
                };
        if (refused) {
            NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, type, listener);
        }
        try {
            NeoForge.EVENT_BUS.post(event);
        } finally {
            if (refused) {
                NeoForge.EVENT_BUS.unregister(listener);
            }
        }
    }
}

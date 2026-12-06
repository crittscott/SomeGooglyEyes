package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.picker.PickerGate;
import com.github.crittscott.somegoogly.picker.PickerSpawnService;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.EntityType;

/**
 * The server-side authorization and rate limits behind the client-driven picker verbs: {@link
 * PickerGate#mayUsePicker} (creative plus permission level 2, verified manually: in-game, a
 * creative player without op cannot toggle the picker, run {@code /sg spawn}, {@code /sg spawnall},
 * or {@code /sg mob}, and an op in creative can) and the {@link PickerGate} rate limits (one
 * request per player per tick, plus a server-wide cooldown on the destructive bulk spawn). {@code
 * ConfigGameTestsLogic.spawnAllDefaultsOff} pins the opt-in config default; these pin the
 * silent-rejection gates that keep unauthorized custom-payload spam from amplifying into server
 * work.
 */
public final class PickerAuthGameTestsLogic {

    private PickerAuthGameTestsLogic() {}

    /**
     * A sender gets at most one picker request per tick, and clearing its record resets the limit.
     * No in-game form, since a player at the keyboard cannot send two picker requests in one tick;
     * guards the server against custom-payload spam from a modified client.
     *
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void pickerRequestsThrottlePerTick(GameTestHelper helper, ServerPlayer player) {
        PickerGate.onPlayerLeft(player.getUUID());
        try {
            helper.assertTrue(
                    PickerGate.allowRequest(player),
                    Component.literal("the first request in a tick is allowed"));
            helper.assertTrue(
                    !PickerGate.allowRequest(player),
                    Component.literal("a second request in the same tick is refused"));

            PickerGate.onPlayerLeft(player.getUUID());
            helper.assertTrue(
                    PickerGate.allowRequest(player),
                    Component.literal(
                            "clearing the player's record lets the next request through"));
        } finally {
            PickerGate.onPlayerLeft(player.getUUID());
        }
        helper.succeed();
    }

    /**
     * {@code allowSpawnAll} arms a server-wide cooldown; a second call inside the window is
     * refused. In game, on a disposable world with {@code allowSpawnAll = true}: as a creative
     * operator, run {@code /sg spawnall minecraft} twice within 10 seconds; the second is refused.
     * After the cooldown it runs again.
     *
     * @param helper the GameTest helper for the test structure
     */
    public static void spawnAllHasAServerWideCooldown(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        PickerGate.onServerStopping();
        try {
            helper.assertTrue(
                    PickerGate.allowSpawnAll(server),
                    Component.literal("the first spawn-all is allowed"));
            helper.assertTrue(
                    !PickerGate.allowSpawnAll(server),
                    Component.literal("a second spawn-all inside the cooldown is refused"));

            PickerGate.onServerStopping();
            helper.assertTrue(
                    PickerGate.allowSpawnAll(server),
                    Component.literal("the cooldown resets when picker state is cleared"));
        } finally {
            PickerGate.onServerStopping();
        }
        helper.succeed();
    }

    /**
     * The picker verbs reach an operator in any game mode, so tab completion doesn't go stale on
     * {@code /gamemode}, and refuse at execution outside creative with a failure result. In game:
     * as an operator in survival, run {@code /sg spawn minecraft:cow}; a red message names the
     * requirement and no cow appears. Switch to creative and tab completion offers {@code /sg
     * spawn} without rejoining.
     *
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void pickerCommandsFailForSurvivalOperators(
            GameTestHelper helper, ServerPlayer player) {
        helper.assertTrue(!player.isCreative(), Component.literal("the fixture reports survival"));
        CommandSourceStack operator =
                player.createCommandSourceStack()
                        .withPermission(Permissions.COMMANDS_GAMEMASTER::equals)
                        .withSuppressedOutput();
        try {
            helper.assertTrue(
                    helper.getLevel()
                                    .getServer()
                                    .getCommands()
                                    .getDispatcher()
                                    .execute("sg spawn minecraft:cow", operator)
                            == 0,
                    Component.literal("a survival operator's spawn should run and report failure"));
        } catch (CommandSyntaxException e) {
            helper.fail(
                    Component.literal(
                            "a survival operator should reach the command, not a parse error: "
                                    + e.getMessage()));
        }
        helper.assertTrue(
                !PickerSpawnService.spawnOne(operator, player, EntityType.ENDER_DRAGON),
                Component.literal("a refused spawn should report failure"));
        helper.succeed();
    }
}

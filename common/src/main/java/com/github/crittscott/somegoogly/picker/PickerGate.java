package com.github.crittscott.somegoogly.picker;

import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

/**
 * Server-side authorization and throttling for client-driven picker operations — the two halves of
 * the same gate, always checked together by the packet handlers.
 *
 * <p>Authorization ({@link #mayUsePicker}) is creative mode plus permission level 2, the level of
 * vanilla {@code /summon}, {@code /tp}, and {@code /fill}: the picker freezes, moves, and spawns
 * mobs and can rewrite blocks without firing the events protection mods listen to, so it is an
 * operator tool. The client CLI and keyboard picker apply the same rule as UX only and are never
 * trusted; packet handlers use {@link #authorized}, which refuses silently so unauthorized
 * custom-payload spam cannot amplify into server feedback packets.
 *
 * <p>Every picker throttle lives here: one request per player per tick, the server-wide spawn-all
 * cooldown, and the two export limits. Each successful export triggers a full datapack reload, so
 * successes have the longer {@link #EXPORT_COOLDOWN_TICKS}; every attempt has the short {@link
 * #EXPORT_ATTEMPT_COOLDOWN_TICKS}, applied before any codec work. Per-player state is released when
 * the player leaves and all of it at server stop, since {@code getTickCount} restarts from 0 with
 * the next (single-player) world and a stale large tick would read as a far-future cooldown.
 */
public final class PickerGate {

    /** Server-wide interval in ticks between {@code /sg spawnall} runs. */
    public static final int SPAWN_ALL_COOLDOWN_TICKS = 200;

    /**
     * Ticks between successful exports per player (10 seconds; failed validation doesn't arm it).
     */
    public static final int EXPORT_COOLDOWN_TICKS = 200;

    /** Cheap attempt throttle applied before codec work, including malformed requests. */
    public static final int EXPORT_ATTEMPT_COOLDOWN_TICKS = 20;

    /** The permission level the picker and {@code /sg admin} require, that of {@code /summon}. */
    private static final int PERMISSION_LEVEL = Commands.LEVEL_GAMEMASTERS;

    private static final String ADMIN_PREFIX = "somegoogly.command.admin.feedback";
    private static final String PICKER_PREFIX = "somegoogly.command.picker.feedback";

    private static final Map<UUID, Integer> LAST_REQUEST_TICK = new HashMap<>();
    private static final Map<UUID, Integer> LAST_EXPORT_ATTEMPT_TICK = new HashMap<>();
    private static final Map<UUID, Integer> LAST_EXPORT_TICK = new HashMap<>();
    private static int lastSpawnAllTick = Integer.MIN_VALUE;

    private PickerGate() {}

    /**
     * Whether {@code player} may use the picker at all: creative mode and permission level 2.
     *
     * @param player the player to check
     * @return whether the player is in creative mode with the picker permission level
     */
    public static boolean mayUsePicker(Player player) {
        return player.isCreative() && player.hasPermissions(PERMISSION_LEVEL);
    }

    /**
     * The stable half of {@link #mayUsePicker}, for a command tree's {@code requires}: whether
     * {@code source} has the permission level. Game mode is checked at execution, since the command
     * tree isn't resent when it changes.
     *
     * @param source the command source to check
     * @return whether the source has the picker permission level
     */
    public static boolean hasPickerPermission(CommandSourceStack source) {
        return source.hasPermission(PERMISSION_LEVEL);
    }

    /**
     * Whether {@code sender} may drive one picker request now: {@link #mayUsePicker}, and not
     * rate-limited this tick.
     *
     * @param sender the player sending the request
     * @return whether the request may proceed
     */
    public static boolean authorized(ServerPlayer sender) {
        return mayUsePicker(sender) && allowRequest(sender);
    }

    /**
     * Permit at most one picker request per player in one server tick.
     *
     * @param player the requesting player, whose request tick is recorded
     * @return whether this is the player's first request this tick
     */
    public static boolean allowRequest(ServerPlayer player) {
        int now = player.serverLevel().getServer().getTickCount();
        Integer last = LAST_REQUEST_TICK.put(player.getUUID(), now);
        return last == null || last != now;
    }

    /**
     * Arm a server-wide cooldown for the destructive bulk-spawn operation.
     *
     * @param server the server whose tick count times the cooldown
     * @return whether the cooldown had expired, in which case it is armed again
     */
    public static boolean allowSpawnAll(MinecraftServer server) {
        int now = server.getTickCount();
        if (lastSpawnAllTick != Integer.MIN_VALUE
                && now - lastSpawnAllTick < SPAWN_ALL_COOLDOWN_TICKS) {
            return false;
        }
        lastSpawnAllTick = now;
        return true;
    }

    /**
     * Arm the export attempt throttle and check both export limits. Returns {@code null} when the
     * export may proceed, or the feedback explaining why it may not.
     *
     * @param server the server whose tick count times the throttles
     * @param playerId the exporting player's UUID
     * @return {@code null} if the export may proceed, otherwise the refusal message
     */
    @Nullable
    public static Component tryExport(MinecraftServer server, UUID playerId) {
        int now = server.getTickCount();
        Integer lastAttempt = LAST_EXPORT_ATTEMPT_TICK.get(playerId);
        if (lastAttempt != null && now - lastAttempt < EXPORT_ATTEMPT_COOLDOWN_TICKS) {
            return Component.translatable("somegoogly.command.picker.export_attempt_cooldown");
        }
        LAST_EXPORT_ATTEMPT_TICK.put(playerId, now);
        Integer last = LAST_EXPORT_TICK.get(playerId);
        if (last != null && now - last < EXPORT_COOLDOWN_TICKS) {
            int seconds =
                    Mth.positiveCeilDiv(
                            EXPORT_COOLDOWN_TICKS - (now - last), SharedConstants.TICKS_PER_SECOND);
            return Component.translatable(
                    seconds == 1
                            ? "somegoogly.command.picker.export_cooldown_one_second"
                            : "somegoogly.command.picker.export_cooldown_many_seconds",
                    seconds);
        }
        return null;
    }

    /**
     * Arm the success cooldown after an export was written.
     *
     * @param server the server whose tick count starts the cooldown
     * @param playerId the exporting player's UUID
     */
    public static void exportSucceeded(MinecraftServer server, UUID playerId) {
        LAST_EXPORT_TICK.put(playerId, server.getTickCount());
    }

    /**
     * Forget a player's request and export throttles; called from {@code
     * ServerServices.onPlayerLeft}.
     *
     * @param playerId the UUID of the player who left
     */
    public static void onPlayerLeft(UUID playerId) {
        LAST_REQUEST_TICK.remove(playerId);
        LAST_EXPORT_ATTEMPT_TICK.remove(playerId);
        LAST_EXPORT_TICK.remove(playerId);
    }

    /**
     * Forget every throttle, including the spawn-all cooldown; called from {@code
     * ServerServices.onServerStopping}.
     */
    public static void onServerStopping() {
        LAST_REQUEST_TICK.clear();
        LAST_EXPORT_ATTEMPT_TICK.clear();
        LAST_EXPORT_TICK.clear();
        lastSpawnAllTick = Integer.MIN_VALUE;
    }

    /**
     * Send {@code message} to {@code player} under the shared picker prefix.
     *
     * @param player the player to tell
     * @param message the message to send
     */
    public static void tell(ServerPlayer player, Component message) {
        player.sendSystemMessage(Component.translatable(PICKER_PREFIX, message));
    }

    /**
     * Report an {@code /sg admin} refusal to the command's sender, under the admin prefix.
     *
     * @param source the command's sender
     * @param message the refusal message
     */
    public static void tellAdminFailure(CommandSourceStack source, Component message) {
        source.sendFailure(Component.translatable(ADMIN_PREFIX, message));
    }

    /**
     * Report an {@code /sg admin} change to the command's sender under the admin prefix, and to
     * other operators and the console, as vanilla does for operator commands that change the world.
     *
     * @param source the command's sender
     * @param message the success message
     */
    public static void tellAdminSuccess(CommandSourceStack source, Component message) {
        source.sendSuccess(() -> Component.translatable(ADMIN_PREFIX, message), true);
    }

    /**
     * Report a refusal to the command's sender, under the shared picker prefix.
     *
     * @param source the command's sender
     * @param key the translation key of the refusal message
     * @param args the translation arguments
     */
    public static void tellFailure(CommandSourceStack source, String key, Object... args) {
        source.sendFailure(
                Component.translatable(PICKER_PREFIX, Component.translatable(key, args)));
    }

    /**
     * Report a result to the command's sender under the shared picker prefix; {@code broadcast}
     * also tells other operators and the console, as vanilla does for commands that change the
     * world.
     *
     * @param source the command's sender
     * @param broadcast whether to also tell other operators and the console
     * @param key the translation key of the result message
     * @param args the translation arguments
     */
    public static void tellSuccess(
            CommandSourceStack source, boolean broadcast, String key, Object... args) {
        source.sendSuccess(
                () -> Component.translatable(PICKER_PREFIX, Component.translatable(key, args)),
                broadcast);
    }
}

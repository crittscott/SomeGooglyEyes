package com.github.crittscott.somegoogly.gametest;

import com.mojang.authlib.GameProfile;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import java.util.UUID;

/** Distinct test players with actual player permission checks and the loader's fake connection. */
final class TestPlayers {
    private TestPlayers() {}

    /**
     * Aim {@code player} straight up, so a use is aimed at nothing; the returned action restores
     * its aim. This version's reaches are fixed by game mode and cannot be shortened, so this
     * relies on nothing standing within five blocks above the player.
     *
     * @param player the player to aim
     * @return an action that restores the player's original pitch
     */
    static Runnable aimAtNothing(Player player) {
        float xRot = player.getXRot();
        player.setXRot(-90.0F);
        return () -> player.setXRot(xRot);
    }

    /**
     * Creates a distinct player in the template's level that shares its connection.
     *
     * @param template the loader's fake player whose level and connection the new player uses
     * @param creative whether the new player is in creative mode rather than survival
     * @param permission the new player's permission level
     * @return the new player
     */
    static ServerPlayer create(ServerPlayer template, boolean creative, int permission) {
        ServerPlayer player =
                new ServerPlayer(
                        template.serverLevel().getServer(),
                        template.serverLevel(),
                        new GameProfile(UUID.randomUUID(), "EyeTest")) {
                    @Override
                    public boolean hasPermissions(int required) {
                        return permission >= required;
                    }
                };
        player.connection = template.connection;
        player.setGameMode(creative ? GameType.CREATIVE : GameType.SURVIVAL);
        return player;
    }
}

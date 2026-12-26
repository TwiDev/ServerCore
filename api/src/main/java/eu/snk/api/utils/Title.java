/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Shows a large text in the middle of the screen of a player.
 */
public final class Title {
    private Title() {}

    /**
     * Show a title to a player.
     *
     * @param player player who sees the title
     * @param title first line, or null
     * @param subtitle second line, or null
     * @param fadeIn time to appear, in ticks (20 ticks = 1 second)
     * @param stay time on the screen, in ticks
     * @param fadeOut time to disappear, in ticks
     */
    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }

    /**
     * Show a title to every player of the server.
     *
     * @param title first line, or null
     * @param subtitle second line, or null
     * @param fadeIn time to appear, in ticks
     * @param stay time on the screen, in ticks
     * @param fadeOut time to disappear, in ticks
     */
    public static void sendTitleToAllPlayers(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendTitle(player, title, subtitle, fadeIn, stay, fadeOut);
        }
    }

    /**
     * Remove the title displayed to a player.
     *
     * @param player player who sees the title
     */
    public static void clearTitle(Player player) {
        sendTitle(player, "", "", 0, 0, 0);
    }
}

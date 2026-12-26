/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Shows a text above the hotbar of a player.
 */
public final class ActionBar {
    /** The client hides the text after about 3 seconds: a longer message is sent again before. */
    private static final int RESEND_DELAY = 40;

    private ActionBar() {}

    /**
     * Show a message for about 3 seconds.
     *
     * @param player player who sees the message
     * @param message text to show
     */
    public static void sendActionBar(Player player, String message) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
    }

    /**
     * Show a message for a given time.
     *
     * @param plugin plugin which schedules the message
     * @param player player who sees the message
     * @param message text to show
     * @param duration time in ticks (20 ticks = 1 second), or a negative number for the default time
     */
    public static void sendActionBar(JavaPlugin plugin, Player player, String message, int duration) {
        sendActionBar(player, message);

        if (duration >= 0) {
            // An empty message hides the text exactly on time
            Bukkit.getScheduler().runTaskLater(plugin, () -> sendActionBar(player, ""), duration + 1L);
        }

        for (int delay = duration - RESEND_DELAY; delay > 0; delay -= RESEND_DELAY) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> sendActionBar(player, message), delay);
        }
    }

    /**
     * Show a message to every player of the server.
     *
     * @param plugin plugin which schedules the message
     * @param message text to show
     */
    public static void sendActionBarToAllPlayers(JavaPlugin plugin, String message) {
        sendActionBarToAllPlayers(plugin, message, -1);
    }

    /**
     * Show a message to every player of the server for a given time.
     *
     * @param plugin plugin which schedules the message
     * @param message text to show
     * @param duration time in ticks, or a negative number for the default time
     */
    public static void sendActionBarToAllPlayers(JavaPlugin plugin, String message, int duration) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendActionBar(plugin, player, message, duration);
        }
    }
}

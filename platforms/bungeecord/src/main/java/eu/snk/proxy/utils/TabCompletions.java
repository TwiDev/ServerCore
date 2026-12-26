/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.utils;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.HashSet;
import java.util.Set;

/**
 * Suggestions shared by the commands of the proxy.
 */
public final class TabCompletions {
    private TabCompletions() {}

    /**
     * Names of the online players, or nothing if the command is not typed by a player.
     *
     * @param sender author of the command
     * @return the names
     */
    public static Set<String> onlinePlayers(CommandSender sender) {
        Set<String> names = new HashSet<>();
        if (!(sender instanceof ProxiedPlayer)) return names;

        for (ProxiedPlayer player : ProxyServer.getInstance().getPlayers()) {
            names.add(player.getName());
        }

        return names;
    }
}

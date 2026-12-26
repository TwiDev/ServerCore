/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.proxy.balancer.ServerBalancers;
import eu.snk.proxy.limbo.LimboServer;
import eu.snk.proxy.limbo.LimboServerSelected;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/** {@code /hub}: goes back to a lobby. */
public class HubCommand extends Command {
    /** Create the command. */
    public HubCommand() {
        super("hub", null, "lobby");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!(commandSender instanceof ProxiedPlayer)) return;
        ProxiedPlayer player = (ProxiedPlayer) commandSender;

        // The player is already waiting for a lobby
        LimboServerSelected selected = LimboServer.selectedServer.get(player);
        if (selected != null && selected.getServerName().equals(ServerBalancers.LOBBY_BALANCER)) return;

        player.connect(ProxyServer.getInstance().getServerInfo(ServerBalancers.LOBBY_BALANCER));
    }
}

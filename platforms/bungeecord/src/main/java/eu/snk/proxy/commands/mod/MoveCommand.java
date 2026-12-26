/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.HashSet;
import java.util.Set;

/** {@code /move [server]}: joins a server, or lists them. */
public class MoveCommand extends Command implements TabExecutor {
    /** Create the command. */
    public MoveCommand() {
        super("move");
    }

    @Override
    public void execute(CommandSender sender, String[] strings) {
        if (!(sender instanceof ProxiedPlayer player)) return;

        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(player.getName());
        if (moderator == null || moderator.getSnkPlayer().getPower() < RankList.ADMINISTRATOR.getPower()) {
            ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
            return;
        }

        if (strings.length == 0) {
            sendServers(sender);
            return;
        }

        ServerInfo serverInfo = ProxyServer.getInstance().getServerInfo(strings[0]);
        if (serverInfo == null || !SnkAPI.get().getServerManager().isServerExist(strings[0])) {
            sender.sendMessage(Lang.get("move.unknown-server"));
            return;
        }

        player.sendMessage(new TextComponent(Lang.get("proxy.connecting", "server", serverInfo.getName())));
        player.connect(serverInfo);
    }

    private void sendServers(CommandSender sender) {
        sender.sendMessage(" ");
        sender.sendMessage(Lang.get("move.title"));
        sender.sendMessage(" ");

        for (SnkServer server : SnkAPI.get().getServerManager().getListServer()) {
            if (server.getServerType() == SnkServerType.PRIVATE) continue;

            ServerInfo serverInfo = ProxyServer.getInstance().getServerInfo(server.getServerName());
            if (serverInfo == null) continue;

            sender.sendMessage(Lang.get("move.server", "server", server.getServerName(), "cached", server.countOnlinePlayers(), "online",
                    serverInfo.getPlayers().size()));
        }

        sender.sendMessage(" ");
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] args) {
        Set<String> cmd = new HashSet<>();

        if (!(commandSender instanceof ProxiedPlayer)) {
            return cmd;
        }

        if (args.length <= 1) {
            for (SnkServer server : SnkAPI.get().getServerManager().getListServer()) {
                if (server.getServerType() == SnkServerType.PRIVATE) continue;

                cmd.add(server.getServerName());
            }
        }

        return cmd;
    }
}

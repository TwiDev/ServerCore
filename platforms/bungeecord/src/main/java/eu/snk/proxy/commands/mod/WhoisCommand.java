/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.proxy.utils.ProtocolVersion;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** {@code /whois [server]}: lists the players and the moderators of one server, or of every server. */
public class WhoisCommand extends Command implements TabExecutor {
    /** Create the command. */
    public WhoisCommand() {
        super("whois");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (sender instanceof ProxiedPlayer && SnkAPI.get().getModeratorManager().getModerator(sender.getName()) == null) {
            ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
            return;
        }

        if (args.length == 0) {
            sendAllServers(sender);
        } else {
            sendServer(sender, args[0]);
        }
    }

    private void sendAllServers(CommandSender sender) {
        sender.sendMessage(" ");
        sender.sendMessage(Lang.get("whois.title"));

        for (SnkServer server : SnkAPI.get().getServerManager().getListServer()) {
            if (server.getServerType() == SnkServerType.PRIVATE) continue;

            TextComponentBuilder tcb = TextComponentBuilder.createTextComponent(
                    Lang.get("whois.server", "server", server.getServerName(), "count", formatPlayerCount(server)));

            StringBuilder moderators = new StringBuilder();
            StringBuilder players = new StringBuilder();

            for (SnkPlayer player : getSortedPlayers(server)) {
                SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(player);
                StringBuilder list = moderator != null && moderator.isModeratorMod() ? moderators : players;

                list.append(Lang.get("whois.player-color"))
                        .append(player.getRank().getPrefix())
                        .append(player.getName())
                        .append(Lang.get("whois.player-separator"));
            }

            if (players.length() > 0) tcb.appendNewComponentBuilder(Lang.get("whois.players", "players", players));
            if (moderators.length() > 0) tcb.appendNewComponentBuilder(Lang.get("whois.moderators", "players", moderators));

            sender.sendMessage(tcb.getActualTextComponent());
            sender.sendMessage(" ");
        }
    }

    private void sendServer(CommandSender sender, String serverName) {
        SnkServer server = SnkAPI.get().getServerManager().getServer(serverName);

        sender.sendMessage("  ");
        if (server == null) {
            sender.sendMessage(Lang.get("whois.unknown-server"));
            return;
        }

        TextComponentBuilder tcb = TextComponentBuilder.createTextComponent(
                Lang.get("whois.server-title", "server", server.getServerName(), "count", formatPlayerCount(server)));

        for (SnkPlayer player : getSortedPlayers(server)) {
            tcb.appendNewComponentBuilder(Lang.get("whois.player", "rank", player.getRank().getPrefix(), "player", player.getName(),
                    "moderation", formatModeration(player), "version", formatVersion(player)));
        }

        sender.sendMessage(tcb.getActualTextComponent());
        sender.sendMessage(" ");
    }

    private static List<SnkPlayer> getSortedPlayers(SnkServer server) {
        return server.getPlayerList().stream().sorted(Comparator.comparingLong(SnkPlayer::getPower)).collect(Collectors.toList());
    }

    private static String formatPlayerCount(SnkServer server) {
        int players = server.getPlayerUUIDList().size();

        return players > 0 ? Lang.get("whois.count", "count", players) : "";
    }

    private static String formatModeration(SnkPlayer player) {
        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(player);
        if (moderator == null) return "";
        if (moderator.isModeratorMod()) return Lang.get("whois.moderation");

        return moderator.isVanish() ? Lang.get("whois.vanish") : "";
    }

    private static String formatVersion(SnkPlayer player) {
        // Null if the player is connected to another proxy
        ProxiedPlayer proxiedPlayer = ProxyServer.getInstance().getPlayer(player.getName());

        return proxiedPlayer != null ? Lang.get("whois.version", "version", ProtocolVersion.of(proxiedPlayer)) : "";
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] strings) {
        return SnkAPI.get().getServerManager().getListServer().stream().map(SnkServer::getServerName).collect(Collectors.toList());
    }
}

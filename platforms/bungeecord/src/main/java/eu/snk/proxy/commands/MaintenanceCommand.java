/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.command.ConsoleCommandSender;

/**
 * Manages the maintenance mode of the servers, not registered by default.
 */
public class MaintenanceCommand extends Command {
    /** Create the command. */
    public MaintenanceCommand() {
        super("maintenance");
    }

    @Override
    public void execute(CommandSender commandSender, String[] args) {
        if (!isAdmin(commandSender)) return;

        if (args.length == 0) {
            commandSender.sendMessage(Lang.get("maintenance.usage"));
            return;
        }

        switch (args[0]) {
            case "add":
                // TODO: whitelist of players, prefixes and addresses
                if (args.length != 4) {
                    commandSender.sendMessage(Lang.get("maintenance.add-usage"));
                } else if (!SnkAPI.get().getServerManager().isServerExist(args[1])) {
                    commandSender.sendMessage(Lang.get("server.unknown"));
                }
                break;
            case "toggle":
                if (args.length != 2) {
                    commandSender.sendMessage(Lang.get("maintenance.toggle-usage"));
                } else {
                    toggle(commandSender, SnkAPI.get().getServerManager().getServer(args[1]));
                }
                break;
        }
    }

    private static boolean isAdmin(CommandSender sender) {
        if (!(sender instanceof ProxiedPlayer)) return sender instanceof ConsoleCommandSender;

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(sender.getName());
        return snkPlayer != null && snkPlayer.getPower() == RankList.ADMINISTRATOR.getPower();
    }

    private static void toggle(CommandSender sender, SnkServer server) {
        if (server == null) {
            sender.sendMessage(Lang.get("server.unknown"));
            return;
        }

        boolean isInMaintenance = server.isInMaintenance();
        server.changeMaintenance(!isInMaintenance);

        sender.sendMessage(Lang.get("maintenance.toggled", "state",
                isInMaintenance ? Lang.get("maintenance.disabled") : Lang.get("maintenance.enabled"), "server", server.getServerName()));
    }
}

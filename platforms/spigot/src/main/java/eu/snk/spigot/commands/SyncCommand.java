/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.common.database.Database;
import eu.snk.api.SnkAPI;
import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.ModeratorManager;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.scheduler.Scheduler;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.UpdatedServerStatus;
import eu.snk.common.players.PlayerManager;
import eu.snk.common.redis.Redis;
import eu.snk.common.servers.Server;
import eu.snk.common.servers.ServerManager;
import eu.snk.common.utils.NetworkConfig;
import eu.snk.spigot.util.Toasts;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** {@code /api}: shows the state of the network, and creates, stops or changes a server. */
@CommandInfo(name = "api", aliases = {"sync", "helios"}, permission = 400, cooldown = 0, onlyPlayer = false)
public class SyncCommand extends CommandBuilder implements TabCompleter {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public SyncCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender sender, Command command, String s, String[] args) {
        if (!(sender instanceof Player) && !(sender instanceof ConsoleCommandSender)) return;

        if (args.length < 2) {
            sendApiInfos(sender);
            return;
        }

        try {
            switch (args[0]) {
                case "test":
                    if (args[1].equals("ad") && args.length == 4 && sender instanceof Player) {
                        sender.sendMessage(Lang.get("network-command.advancements-sent"));
                        Toasts.send((Player) sender, args[3], args[2], "test");
                    }
                    break;
                case "player":
                    managePlayer(sender, args);
                    break;
                case "squad":
                    manageSquad(sender, args);
                    break;
                case "createserver":
                    createServer(sender, args[1]);
                    break;
                case "server":
                    manageServer(sender, args);
                    break;
            }
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Lang.get("network-command.invalid-argument"));
        }
    }

    /**
     * /api player (name) setrank (rank).
     */
    private void managePlayer(CommandSender sender, String[] args) {
        if (sender instanceof Player && SnkPlayer.getPlayer(sender.getName()).getPower() < RankList.ADMINISTRATOR.getPower()) return;
        if (args.length != 4 || !args[2].equals("setrank")) return;

        SnkOfflinePlayer target = SnkAPI.get().getPlayerManager().getOfflinePlayer(args[1]);
        if (!target.isExists()) return;

        ModeratorManager moderatorManager = SnkAPI.get().getModeratorManager();
        RankList rank = RankList.valueOf(args[3]);

        if (rank.getPower() < RankList.MODERATOR.getPower()) {
            SnkPlayerModerator moderator = moderatorManager.getModerator(target.getName());
            if (moderator != null) moderator.disconnectModerator();
        }

        target.setPower(rank.getPower());

        if (rank.getPower() >= RankList.MODERATOR.getPower() && target.isConnected()) {
            moderatorManager.loadModerator(SnkPlayer.getPlayer(target.getName()));
        }

        sender.sendMessage(Lang.get("network-command.rank-changed", "rank", rank, "player", target.getName()));
    }

    /**
     * /api squad (name) save.
     */
    private void manageSquad(CommandSender sender, String[] args) {
        if (args.length != 3) {
            sender.sendMessage(Lang.get("network-command.squad-usage"));
            return;
        }

        if (!SnkAPI.get().getSquadManager().exists(args[1])) {
            sender.sendMessage(Lang.get("network-command.unknown-squad"));
            return;
        }

        if (args[2].equals("save")) {
            SnkAPI.get().getSquadManager().getSquad(args[1]).clearCache();
            sender.sendMessage(Lang.get("network-command.squad-saved"));
        }
    }

    /**
     * /api createserver (type).
     */
    private void createServer(CommandSender sender, String type) {
        SnkServerType serverType;
        try {
            serverType = SnkServerType.valueOf(type);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Lang.get("network-command.invalid-server-type"));
            return;
        }

        if (serverType.getTaskName() == null) {
            sender.sendMessage(Lang.get("network-command.invalid-task"));
            return;
        }

        sender.sendMessage(Lang.get("network-command.server-creation", "type", serverType.getName()));
        Redis.publishJson(
                Server.SERVER_TOPIC, new UpdatedServerStatus(serverType.getTaskName(), -1, UpdatedServerStatus.StatusType.CREATE));
    }

    /**
     * /api server (name) [stop/setslots/setmaintenance/setpower] [value]
     */
    private void manageServer(CommandSender sender, String[] args) {
        SnkServer server = SnkAPI.get().getServerManager().getServer(args[1]);
        if (server == null) {
            sender.sendMessage(Lang.get("network-command.unknown-server"));
            return;
        }

        if (args.length == 2) {
            sendServerInfos(sender, server);
            return;
        }

        String serverName = server.getServerName();

        if (args[2].equals("stop")) {
            Redis.publishJson(Server.SERVER_TOPIC,
                    new UpdatedServerStatus(serverName, server.getServerId(), UpdatedServerStatus.StatusType.SHUTDOWN));
            sender.sendMessage(Lang.get("network-command.server-stop", "server", serverName));
            return;
        }

        if (args.length < 4) return;

        switch (args[2]) {
            case "setslots":
                int slots = Integer.parseInt(args[3]);
                server.setMaxPlayers(slots);
                sender.sendMessage(Lang.get("network-command.slots-changed", "slots", slots, "server", serverName));
                break;
            case "setmaintenance":
                boolean maintenance = Boolean.parseBoolean(args[3]);
                server.changeMaintenance(maintenance);
                sender.sendMessage(Lang.get("network-command.maintenance-changed", "value", maintenance, "server", serverName));
                break;
            case "setpower":
                int power = Integer.parseInt(args[3]);
                server.setPowerAccess(power);
                sender.sendMessage(Lang.get("network-command.power-changed", "power", power, "server", serverName));
                break;
        }
    }

    private void sendServerInfos(CommandSender sender, SnkServer server) {
        String nodeName = server.getServerIP().getIp().replace(NetworkConfig.NODE_ADDRESS, "Node-1");

        sender.sendMessage("");
        sender.sendMessage(Lang.get("network-command.server.title"));
        sender.sendMessage("");
        sender.sendMessage(Lang.get("network-command.server.name", "server", server.getServerName()));
        sender.sendMessage(Lang.get("network-command.server.type", "type", server.getServerType()));
        sender.sendMessage(
                Lang.get("network-command.server.players", "online", server.getPlayerUUIDList().size(), "slots", server.getMaxPlayers()));
        sender.sendMessage(Lang.get("network-command.server.port", "port", server.getServerIP().getPort()));
        sender.sendMessage(Lang.get("network-command.server.node", "node", nodeName));
        sender.sendMessage(Lang.get("network-command.server.status", "status", server.getServerStatus()));
        sender.sendMessage(Lang.get("network-command.server.power", "power", server.getPowerAccess()));
        sender.sendMessage("");
    }

    private void sendApiInfos(CommandSender sender) {
        sender.sendMessage(Lang.get("network-command.api.collecting"));
        sender.sendMessage("");
        sender.sendMessage(Lang.get("network-command.api.title"));
        sender.sendMessage("");

        Scheduler.runTask(() -> {
            long start = System.currentTimeMillis();
            Database.players().findByName(sender.getName());
            long responseTime = System.currentTimeMillis() - start;

            boolean serverSync = SnkAPI.get().getServerManager().isServerExist(SnkAPI.get().getServerName());

            sender.sendMessage(Lang.get("network-command.api.response-time", "time", responseTime));
            sender.sendMessage(
                    Lang.get("network-command.api.player-cache", "size", Redis.client().getMap(PlayerManager.PLAYERS_MAP).size()));
            sender.sendMessage(
                    Lang.get("network-command.api.server-cache", "size", Redis.client().getMap(ServerManager.REDIS_MAP_KEY).size()));
            sender.sendMessage(Lang.get("network-command.api.synchronization", "state",
                    serverSync ? Lang.get("network-command.api.active") : Lang.get("network-command.api.inactive")));
            sender.sendMessage("");
        });
    }

    @Nullable
    @Override
    public List<String> onTabComplete(
            @NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (strings.length == 1) {
            return Arrays.asList("player", "server", "createserver");
        }

        if (strings[0].equalsIgnoreCase("createserver")) {
            return Arrays.stream(SnkServerType.values()).map(Enum::toString).collect(Collectors.toList());
        }

        if (strings[0].equalsIgnoreCase("player")) {
            if (strings.length > 2) {
                if (strings[2].equalsIgnoreCase("setrank")) {
                    if (strings.length > 3) {
                        return Arrays.stream(RankList.values()).map(Enum::toString).collect(Collectors.toList());
                    }
                }

                return Arrays.asList("setrank");
            }
        }

        if (strings[0].equalsIgnoreCase("server")) {
            if (strings.length > 2) {
                if (strings[2].equalsIgnoreCase("setmaintenance")) {
                    if (strings.length > 3) {
                        return Arrays.asList("true", "false");
                    }
                }

                return Arrays.asList("setmaintenance", "setslots", "setpower", "stop");
            } else {
                return SnkAPI.get().getServerManager().getListServer().stream().map(SnkServer::getServerName).collect(Collectors.toList());
            }
        }

        return new ArrayList<>();
    }
}

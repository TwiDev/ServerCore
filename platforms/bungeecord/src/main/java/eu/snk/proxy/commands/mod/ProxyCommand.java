/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod;

import eu.snk.api.lang.Lang;
import eu.snk.api.limbo.LimboRequest;
import eu.snk.api.limbo.LimboRequestPriority;
import eu.snk.api.limbo.LimboType;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.common.CoreAPI;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.proxy.CoreBungee;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

import java.net.InetSocketAddress;

/**
 * Debug command, not registered by default.
 */
public class ProxyCommand extends Command {
    /** Create the command. */
    public ProxyCommand() {
        super("proxy");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 0) return;

        if (args[0].equals("joinLimbo")) {
            Redis.publishJson(RedisTopics.LIMBO_REQUESTS,
                    new LimboRequest(sender.getName(), SnkPlayer.getPlayer(sender.getName()).getUUID(), LimboType.QUEUE, "World-1",
                            LimboRequestPriority.NORMAL));
            return;
        }
        if (!(sender instanceof ProxiedPlayer)) return;
        if (CoreAPI.get().getPlayerManager().getPlayer(sender.getName()).getRank().getPower() < RankList.RESPONSABLE.getPower()) return;

        ProxiedPlayer player = (ProxiedPlayer) sender;

        if (args[0].equals("updateQueue")) {
            CoreBungee.getInstance().getLimboServer().updateQueue(null);
            player.sendMessage(new TextComponent(Lang.get("proxies.queue-updated")));
            return;
        }

        if (args[0].equals("load")) {
            if (args.length != 4) {
                sender.sendMessage(new TextComponent(Lang.get("proxies.usage")));
                return;
            }

            if (ProxyServer.getInstance().getServers().containsKey(args[2])) {
                sender.sendMessage(new TextComponent(Lang.get("proxies.already-loaded")));
                return;
            }

            ServerInfo serverInfo = ProxyServer.getInstance().constructServerInfo(
                    args[2], new InetSocketAddress(args[1], Integer.parseInt(args[3])), "", false);

            ProxyServer.getInstance().getServers().put(args[2], serverInfo);

            sender.sendMessage(new TextComponent(Lang.get("proxies.added", "server", args[2])));

        } else if (args[0].equals("remove")) {
            if (args.length != 3) {
                sender.sendMessage(new TextComponent(Lang.get("proxies.remove-usage")));
                return;
            }

            if (!ProxyServer.getInstance().getServers().containsKey(args[1])) {
                sender.sendMessage(new TextComponent(Lang.get("proxies.not-loaded")));
                return;
            }

            ProxyServer.getInstance().getServers().remove(args[1]);
            sender.sendMessage(new TextComponent(Lang.get("proxies.removed", "server", args[1])));
        }
    }
}

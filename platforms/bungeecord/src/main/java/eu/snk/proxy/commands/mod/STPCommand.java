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
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.utils.STPRequest;
import eu.snk.proxy.utils.ProxyMessages;
import eu.snk.proxy.utils.TabCompletions;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.Set;

/** {@code /stp <player>}: joins the server of a player, then teleports to him. */
public class STPCommand extends Command implements TabExecutor {
    /** Create the command. */
    public STPCommand() {
        super("stp");
    }

    @Override
    public void execute(CommandSender sender, String[] strings) {
        if (!(sender instanceof ProxiedPlayer)) return;

        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(sender.getName());
        if (moderator == null) {
            ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
            return;
        }

        if (strings.length == 1) {
            Redis.publishJson(RedisTopics.STP, new STPRequest(sender.getName(), strings[0]));
        } else {
            moderator.setCible("none");
            sender.sendMessage(Lang.get("moderation.target-reset"));
        }
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] args) {
        Set<String> names = TabCompletions.onlinePlayers(commandSender);
        names.remove(commandSender.getName());

        return names;
    }
}

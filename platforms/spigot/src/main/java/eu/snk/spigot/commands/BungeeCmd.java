/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.utils.CommandRequest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

/** {@code /cmd <command>}: executes a command of the proxy. It is needed for the clickable messages sent by a game server. */
@CommandInfo(name = "cmd", permission = 500, cooldown = 0L)
public class BungeeCmd extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public BungeeCmd(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        if (strings.length == 0) return;

        String[] args = Arrays.copyOfRange(strings, 1, strings.length);
        Redis.publishJson(RedisTopics.BUNGEE_COMMAND, new CommandRequest(commandSender.getName(), args, strings[0]));
    }
}

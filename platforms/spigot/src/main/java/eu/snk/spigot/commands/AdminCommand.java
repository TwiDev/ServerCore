/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.limbo.LimboRequest;
import eu.snk.api.limbo.LimboType;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /admin <op|joinQueue <server>>}: tools of the administrators. */
@CommandInfo(name = "admin", permission = 777)
public class AdminCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public AdminCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        if (strings.length == 0) return;

        if (strings[0].equalsIgnoreCase("op")) {
            commandSender.setOp(true);
        } else if (strings[0].equalsIgnoreCase("joinQueue") && strings.length == 2) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(commandSender.getName());
            if (snkPlayer == null) return;

            Redis.publishJson(
                    RedisTopics.LIMBO_REQUESTS, new LimboRequest(snkPlayer.getName(), snkPlayer.getUUID(), LimboType.QUEUE, strings[1]));
        }
    }
}

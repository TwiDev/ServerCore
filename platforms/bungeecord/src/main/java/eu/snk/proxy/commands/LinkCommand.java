/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.redis.Redis;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.security.SecureRandom;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Links the player to his website account, not registered by default.
 */
public class LinkCommand extends Command {
    /** Create the command. */
    public LinkCommand() {
        super("link");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        ProxiedPlayer proxiedPlayer = (ProxiedPlayer) commandSender;

        RedissonClient redissonClient = Redis.client();
        int leftLimit = 48; // numeral '0'
        int rightLimit = 122; // letter 'z'
        int targetStringLength = 6;
        // The code gives access to the account: it must not be predictable
        Random random = new SecureRandom();

        String generatedString = random.ints(leftLimit, rightLimit + 1)
                                         .filter(i -> (i <= 57 || i >= 65) && (i <= 90 || i >= 97))
                                         .limit(targetStringLength)
                                         .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                                         .toString();

        RBucket<String> rBucket = redissonClient.getBucket("linkKey:" + generatedString);
        rBucket.set(proxiedPlayer.getName() + ";" + SnkPlayer.getPlayer(proxiedPlayer.getName()).getUUID());
        rBucket.expire(60, TimeUnit.SECONDS);
        proxiedPlayer.sendMessage(Lang.get("link.success"));
        proxiedPlayer.sendMessage(Lang.get("link.code", "code", generatedString));
    }
}

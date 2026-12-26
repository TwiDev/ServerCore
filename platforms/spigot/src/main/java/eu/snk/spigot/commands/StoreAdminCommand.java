/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.common.store.StoreDelivery;
import eu.snk.spigot.CoreSpigot;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Command used by the online store to deliver the purchases.
 */
public class StoreAdminCommand implements CommandExecutor {
    private static final String PERMISSION = "admin.artemis";

    private final StoreDelivery storeDelivery = new StoreDelivery(CoreSpigot.getInstance().getLogger());

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!commandSender.hasPermission(PERMISSION)) return false;

        if (commandSender instanceof Player) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(commandSender.getName());
            if (snkPlayer == null || snkPlayer.getRank().getPower() < RankList.ADMINISTRATOR.getPower()) return false;
        }

        try {
            return storeDelivery.deliver(commandSender.getName(), strings);
        } catch (IllegalArgumentException e) {
            commandSender.sendMessage(Lang.get("command.illegal-argument"));
            return true;
        }
    }
}

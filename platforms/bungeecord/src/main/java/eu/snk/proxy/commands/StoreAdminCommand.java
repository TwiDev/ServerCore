/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.common.store.StoreDelivery;
import eu.snk.proxy.CoreBungee;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/**
 * Command used by the online store to deliver the purchases.
 */
public class StoreAdminCommand extends Command {
    private static final String PERMISSION = "admin.artemis";

    private final StoreDelivery storeDelivery = new StoreDelivery(CoreBungee.getInstance().getLogger());

    /** Create the command. */
    public StoreAdminCommand() {
        super("artemis", PERMISSION);
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!commandSender.hasPermission(PERMISSION)) return;

        if (commandSender instanceof ProxiedPlayer) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(commandSender.getName());
            if (snkPlayer == null || snkPlayer.getRank().getPower() < RankList.ADMINISTRATOR.getPower()) return;
        }

        try {
            storeDelivery.deliver(commandSender.getName(), strings);
        } catch (IllegalArgumentException e) {
            commandSender.sendMessage(Lang.get("command.illegal-argument"));
        }
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.utils.TimerUtils;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.offers.BoxOffers;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/** {@code /reward}: gives the chests offered with the ranks of the store, every 14 days. */
@CommandInfo(name = "reward", aliases = {"rank", "claim"})
public class RewardCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public RewardCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        Player player = (Player) commandSender;
        if (CoreSpigot.getInstance().getServerType() != SnkServerType.MAIN
                && CoreSpigot.getInstance().getServerType() != SnkServerType.DEV) {
            player.sendMessage(Lang.get("command.game-server-only"));
            return;
        }

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

        if (snkPlayer == null) return;

        RankList rankList = snkPlayer.getRank();

        long nextReward = System.currentTimeMillis();

        if (snkPlayer.isStoreDataExists("nextDropRewards")) {
            nextReward = Long.parseLong(snkPlayer.getStoreData().getOrDefault("nextDropRewards", String.valueOf(nextReward)).toString());
        }

        if (nextReward <= System.currentTimeMillis()) {
            List<StoreOffer> storeOffers = new ArrayList<>();
            if (rankList.getPower() >= RankList.SUBSCRIBER.getPower()) {
                storeOffers.add(new BoxOffers(BoxOffers.StoreBox.ORIGINAL));
            } else if (rankList.getPower() >= RankList.PREMIUM.getPower()) {
                storeOffers.add(new BoxOffers(BoxOffers.StoreBox.COLOSSAL));
            } else if (rankList.getPower() >= RankList.SUPPORT.getPower()) {
                storeOffers.add(new BoxOffers(BoxOffers.StoreBox.BESTIAL));
            }

            if (storeOffers.isEmpty()) {
                player.sendMessage(Lang.get("rewards.none"));
                return;
            }

            snkPlayer.setStoreData("nextDropRewards", String.valueOf(System.currentTimeMillis() + 14L * 24L * 60L * 60L * 1000L));

            player.sendMessage(Lang.get("rewards.received"));

            storeOffers.forEach(storeOffer -> {
                player.sendMessage(Lang.get("rewards.item", "name", storeOffer.getDisplayName()));

                snkPlayer.setStoreData(storeOffer.getStoredName(), storeOffer.getStoredData());
            });

            player.chat("/use");
        } else {
            long waitingTime = (nextReward - System.currentTimeMillis()) / 1000L;

            player.sendMessage(Lang.get("rewards.cooldown", "time", TimerUtils.getTimeCooldown(Math.toIntExact(waitingTime))));
        }
    }
}

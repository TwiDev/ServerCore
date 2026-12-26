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
import eu.snk.spigot.store.offers.BoosterOffers;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /merci}: thanks the player who bought the active booster. He receives a Titan Coin. */
@CommandInfo(name = "merci", aliases = {"thank", "ty"})
public class MerciCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public MerciCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        Player player = (Player) commandSender;
        BoosterOffers.ActualBooster booster = BoosterOffers.ACTUAL_BOOSTER;

        if (booster == null) {
            commandSender.sendMessage(Lang.get("booster.thanks.none"));
            return;
        }

        if (booster.getThankedPlayers().contains(player.getUniqueId())) {
            commandSender.sendMessage(Lang.get("booster.thanks.already"));
            return;
        }

        if (booster.getAuthor().equals(player.getName())) {
            commandSender.sendMessage(Lang.get("booster.thanks.yourself"));
            return;
        }

        booster.getThankedPlayers().add(player.getUniqueId());

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        commandSender.sendMessage(
                Lang.get("booster.thanks.sent", "player", booster.getAuthor(), "booster", booster.getStoreBooster().getDisplayName()));

        Player target = Bukkit.getPlayer(booster.getAuthor());
        if (target == null) return;

        target.sendMessage(Lang.get("booster.thanks.received", "player", player.getName()));

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(target.getName());
        if (snkPlayer != null) snkPlayer.setSolde(snkPlayer.getSolde() + 1);
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.events.PlayerUnloadProfileEvent;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.utils.Title;
import eu.snk.common.CoreAPI;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.inventory.ChooseProfileInventory;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.redisson.api.RTopic;

/** {@code /profil}: saves the current game profile and chooses another one. */
@CommandInfo(name = "profil", aliases = {"switch", "profile"}, cooldown = 10L)
public class ProfileCommand extends CommandBuilder {
    final RTopic switchPlayers = Redis.reader().getTopic(RedisTopics.SWITCH_PLAYERS);

    /**
     * Register the command, and listen to the proxies which ask for a change of profile.
     *
     * @param plugin plugin which declares the command
     */
    public ProfileCommand(JavaPlugin plugin) {
        super(plugin);

        switchPlayers.addListener(String.class, (charSequence, s) -> {
            Player player = Bukkit.getPlayer(s);

            if (player != null && player.isOnline()) {
                SnkPlayer snkPlayer = CoreAPI.get().getPlayerManager().getPlayer(player.getName());

                if (!snkPlayer.isSync()) {
                    snkPlayer.sendMessage(Lang.get("profile.change-impossible"));
                    return;
                }

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        NetworkPlayer networkPlayer = (NetworkPlayer) snkPlayer;
                        networkPlayer.clearProfile();

                        player.teleport(new Location(Bukkit.getWorld("world"), -102.3, 67, -178.7, 0, 0));

                        if (!player.isOnline()) return;

                        new ChooseProfileInventory().openGui(player);
                    }
                }.runTaskLater(CoreSpigot.getInstance(), 30);
            }
        });
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        if (commandSender instanceof Player) {
            Player player = (Player) commandSender;

            if (CoreSpigot.getInstance().getServerType() == SnkServerType.MAIN
                    || CoreAPI.get().getServer().getServerType() == SnkServerType.DEV) {
                SnkPlayer snkPlayer = CoreAPI.get().getPlayerManager().getPlayer(player.getName());

                player.setCooldown(Material.NETHER_PORTAL, 40);

                Bukkit.getScheduler().runTask(CoreSpigot.getInstance(), () -> {
                    Title.sendTitle(player, "☻", "", 20, 200, 0);

                    Bukkit.getPluginManager().callEvent(new PlayerUnloadProfileEvent(player, snkPlayer));
                });

            } else {
                player.sendMessage(Lang.get("profile.game-server-only"));
            }
        }
    }
}

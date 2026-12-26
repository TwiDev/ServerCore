/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.spigot.store.inventories.CollectibleInventory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /collectible}: opens the list of the purchases. */
@CommandInfo(name = "collectible", cooldown = 3L, aliases = {"use", "loot", "achats"})
public class CollectibleCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public CollectibleCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        new CollectibleInventory().openGui((Player) commandSender);
    }
}

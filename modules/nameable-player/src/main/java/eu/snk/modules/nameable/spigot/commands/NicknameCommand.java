/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot.commands;

import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.modules.nameable.spigot.inventories.NicknameInventory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /nick}: opens the menu of the nicknames. */
@CommandInfo(name = "nick", aliases = {"nickname", "unnick", "rename", "surnom"}, permission = 500, cooldown = 3L)
public class NicknameCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public NicknameCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        Player player = (Player) commandSender;

        new NicknameInventory().openGui(player);
    }
}

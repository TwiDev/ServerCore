/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.api.SnkAPI;
import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.spigot.moderator.ModeratorModManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /vanish}: makes the moderator visible or invisible. */
@CommandInfo(name = "vanish", cooldown = 0L, permission = 500)
public class VanishCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public VanishCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        Player player = (Player) commandSender;
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

        SnkPlayerModerator snkPlayerModAuthor = SnkAPI.get().getModeratorManager().getModerator(snkPlayer.getUUID());

        if (snkPlayerModAuthor == null) {
            TextComponentBuilder.createTextComponent(Lang.get("command.prefix"))
                    .appendNewComponentBuilder(Lang.get("command.no-permission-staff"))
                    .setColor(ChatColor.RED)
                    .sendTo(player.getName());
            return;
        }

        ModeratorModManager.setVanish(snkPlayerModAuthor, player, !snkPlayerModAuthor.isVanish(), true);
    }
}

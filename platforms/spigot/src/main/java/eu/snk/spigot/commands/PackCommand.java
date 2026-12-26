/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import com.viaversion.viaversion.api.Via;
import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.common.utils.NetworkConfig;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /pack}: loads the resource pack again. */
@CommandInfo(name = "pack", aliases = {"texture"})
public class PackCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public PackCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        Player player = (Player) commandSender;
        String name = Via.getAPI().getPlayerProtocolVersion(player.getUniqueId()).getName();

        if (strings.length == 1 && strings[0].equalsIgnoreCase("toggle")) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

            boolean packWarning = Boolean.parseBoolean(snkPlayer.getSetting(SnkPlayerSettings.PACK_WARNING).toString());
            if (packWarning) {
                player.sendMessage(Lang.get("pack.warnings-disabled"));
            } else {
                player.sendMessage(Lang.get("pack.warnings-enabled"));
            }

            snkPlayer.setSetting(SnkPlayerSettings.PACK_WARNING, Boolean.toString(!packWarning));

            return;
        }

        player.setResourcePack(NetworkConfig.RESOURCE_PACK_URL + "?v=" + name);
    }
}

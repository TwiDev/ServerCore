/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod.staff;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.SnkPlayerModerator;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/** {@code /staff <message>}: talks to the moderators. */
public class StaffCommand extends Command {
    /** Create the command. */
    public StaffCommand() {
        super("staff");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) return;

        ProxiedPlayer player = (ProxiedPlayer) sender;
        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(player.getName());

        if (moderator == null) {
            TextComponentBuilder.createTextComponent(Lang.get("staff-chat.no-permission")).sendTo(player.getName());
            return;
        }

        if (args.length == 0) {
            TextComponentBuilder.createTextComponent(Lang.get("staff-chat.usage", "command", this.getName())).sendTo(player.getName());
            return;
        }

        SnkAPI.get().getModeratorManager().sendToModerators(TextComponentBuilder.createTextComponent(
                Lang.get("staff-chat.message", "player", player.getName(), "message", String.join(" ", args))));
    }
}

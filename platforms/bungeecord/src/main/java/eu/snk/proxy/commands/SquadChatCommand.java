/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.squad.Squad;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

import java.util.UUID;

/** {@code /c}: talks to the members of the squad, on every server. */
public class SquadChatCommand extends Command {
    /** Create the command. */
    public SquadChatCommand() {
        super("c", null, "s", "clanchat", "squadchat");
    }

    @Override
    public void execute(CommandSender commandSender, String[] args) {
        if (!(commandSender instanceof ProxiedPlayer)) return;
        ProxiedPlayer player = (ProxiedPlayer) commandSender;

        Squad squad = SnkAPI.get().getSquadManager().getSquadByPlayer(player.getName());
        if (squad == null) {
            player.sendMessage(new TextComponent(Lang.get("squad-chat.no-squad")));
            return;
        }

        if (args.length == 0) {
            player.sendMessage(new TextComponent(Lang.get("squad-chat.usage")));
            return;
        }

        TextComponent message = new TextComponent(
                Lang.get("squad-chat.message", "squad", squad.getName(), "player", player.getName(), "message", String.join(" ", args)));

        for (UUID memberId : squad.getData().getMembers().keySet()) {
            SnkPlayer member = SnkPlayer.getPlayer(memberId);
            if (member != null) member.sendMessage(message);
        }
    }
}

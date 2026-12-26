/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.api.lang.Lang;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/** {@code /r}: answers the last private message. */
public class ReplyCommand extends Command {
    /** Create the command. */
    public ReplyCommand() {
        super("r", null, "reply");
    }

    @Override
    public void execute(CommandSender commandSender, String[] args) {
        if (!(commandSender instanceof ProxiedPlayer)) {
            return;
        }

        ProxiedPlayer player = (ProxiedPlayer) commandSender;

        if (args.length > 0) {
            if (!MsgCommand.LAST_CONVERSATION.containsKey(player)) {
                player.sendMessage(new TextComponent(Lang.get("private-messages.no-conversation")));
                return;
            }

            ProxiedPlayer target = MsgCommand.LAST_CONVERSATION.get(player);
            MsgCommand.send(player, target, args, 0);
        } else {
            player.sendMessage(new TextComponent(Lang.get("private-messages.reply-usage")));
        }
    }
}

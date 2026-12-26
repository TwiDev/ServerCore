/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SettingsGroup;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.proxy.utils.TabCompletions;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;

/** {@code /msg}: sends a private message to a player of the network. */
public class MsgCommand extends Command implements TabExecutor {
    /** Last player who talked with each player, used by {@code /r}. */
    public static final HashMap<ProxiedPlayer, ProxiedPlayer> LAST_CONVERSATION = new HashMap<>();

    /** Create the command. */
    public MsgCommand() {
        super("msg", null, "message", "tell", "m");
    }

    @Override
    public void execute(CommandSender commandSender, String[] args) {
        if (!(commandSender instanceof ProxiedPlayer)) {
            return;
        }

        ProxiedPlayer player = (ProxiedPlayer) commandSender;

        if (args.length >= 2) {
            ProxiedPlayer target = ProxyServer.getInstance().getPlayer(args[0]);

            if (target == null || !target.isConnected()) {
                player.sendMessage(new TextComponent(Lang.get("private-messages.player-offline")));
                return;
            }

            if (player.getName().equals(target.getName())) {
                player.sendMessage(new TextComponent(Lang.get("private-messages.to-yourself")));
                return;
            }

            send(player, target, args, 1);

        } else {
            player.sendMessage(new TextComponent(Lang.get("private-messages.usage")));
        }
    }

    /**
     * Send a private message, if the settings of the receiver allow it.
     *
     * @param player player who writes
     * @param target player who receives
     * @param args words typed after the command
     * @param preArgs number of words before the message
     */
    public static void send(ProxiedPlayer player, ProxiedPlayer target, String[] args, int preArgs) {
        if (target == null || !target.isConnected()) {
            player.sendMessage(new TextComponent(Lang.get("private-messages.target-offline")));
            return;
        }

        SnkPlayer targetSnkPlayer = SnkPlayer.getPlayer(target.getName());
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
        if (targetSnkPlayer == null || snkPlayer == null) return;

        if (SettingsGroup.valueOf(targetSnkPlayer.getSetting(SnkPlayerSettings.ALLOW_DM).toString()) != SettingsGroup.ALL) {
            player.sendMessage(new TextComponent(Lang.get("private-messages.disabled")));
            return;
        }

        String content = String.join(" ", Arrays.copyOfRange(args, preArgs, args.length));

        player.sendMessage(new TextComponent(Lang.get("private-messages.sent", "rank", targetSnkPlayer.getRank().getPrefix(), "player",
                targetSnkPlayer.getName(), "message", content)));

        target.sendMessage(new TextComponent(Lang.get(
                "private-messages.received", "rank", snkPlayer.getRank().getPrefix(), "player", snkPlayer.getName(), "message", content)));

        LAST_CONVERSATION.put(target, player);
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] args) {
        if (args.length > 1) return Collections.emptySet();

        Set<String> names = TabCompletions.onlinePlayers(commandSender);
        names.remove(commandSender.getName());

        return names;
    }
}

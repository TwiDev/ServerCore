/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod.punish;

import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.DateUtility;
import eu.snk.common.CoreAPI;
import eu.snk.proxy.listeners.LoginListener;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.connection.ProxiedPlayer;

/** {@code /mute <player> <duration> <reason>}: prevents a player from using the chat. */
public class MuteCommand extends PunishCommand {
    /** Create the command. */
    public MuteCommand() {
        super("mute", Lang.get("punish.mute.arguments"), 2);
    }

    @Override
    protected void punish(ProxiedPlayer player, SnkPlayerModerator moderator, SnkOfflinePlayer target, String[] args, String reason) {
        if (target.isMute()) {
            ProxyMessages.sendError(player, Lang.get("punish.mute.already"));
            return;
        }

        mutePlayer(target, args[1], moderator, reason);
    }

    /**
     * Mute a player and tell the moderators.
     *
     * @param target player to mute
     * @param duration duration, see {@link eu.snk.api.utils.DateUtility#toTimeStamp(String)}
     * @param moderator moderator who gives the sanction
     * @param reason reason shown to the player
     */
    public static void mutePlayer(SnkOfflinePlayer target, String duration, SnkPlayerModerator moderator, String reason) {
        ProxiedPlayer author = BungeeCord.getInstance().getPlayer(moderator.getUUID());

        long durationTime = DateUtility.toTimeStamp(duration);
        if (durationTime == INVALID_DURATION) {
            if (author != null) ProxyMessages.sendError(author, Lang.get("punish.invalid-duration", "duration", duration));
            return;
        }

        long end = DateUtility.addToCurrentTimeStamp(durationTime);
        Sanction.SanctionModel sanction = target.mutePlayer(reason, end, moderator);
        if (sanction == null) {
            if (author != null) ProxyMessages.sendError(author, Lang.get("punish.error"));
            return;
        }

        CoreAPI.get().getModeratorManager().sendToModerators(TextComponentBuilder.createTextComponent(
                Lang.get("punish.mute.notification", "moderator", SnkPlayer.getPlayer(moderator.getUUID()).getName(), "player",
                        target.getName(), "date", DateUtility.getMessage(end), "reason", reason)));

        ProxiedPlayer onlinePlayer = BungeeCord.getInstance().getPlayer(target.getName());
        if (onlinePlayer != null && onlinePlayer.isConnected()) {
            // The new sanction will be loaded with the next message of the player
            LoginListener.mute.remove(onlinePlayer);
            onlinePlayer.sendMessage(sanction.getSancMessage().getTotalTextComponent());
        }
    }
}

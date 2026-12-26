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
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.connection.ProxiedPlayer;

/** {@code /ban <player> <duration> <reason>}: bans a player, connected or not. */
public class BanCommand extends PunishCommand {
    /** Create the command. */
    public BanCommand() {
        super("ban", Lang.get("punish.ban.arguments"), 2);
    }

    @Override
    protected void punish(ProxiedPlayer player, SnkPlayerModerator moderator, SnkOfflinePlayer target, String[] args, String reason) {
        if (target.isBan()) {
            ProxyMessages.sendError(player, Lang.get("punish.ban.already"));
            return;
        }

        banPlayer(target, args[1], moderator, reason);
    }

    /**
     * Ban a player, disconnect him and tell the moderators.
     *
     * @param target player to ban
     * @param duration duration, see {@link eu.snk.api.utils.DateUtility#toTimeStamp(String)}
     * @param moderator moderator who gives the sanction
     * @param reason reason shown to the player
     */
    public static void banPlayer(SnkOfflinePlayer target, String duration, SnkPlayerModerator moderator, String reason) {
        ProxiedPlayer author = BungeeCord.getInstance().getPlayer(moderator.getUUID());

        long durationTime = DateUtility.toTimeStamp(duration);
        if (durationTime == INVALID_DURATION) {
            if (author != null) ProxyMessages.sendError(author, Lang.get("punish.invalid-duration", "duration", duration));
            return;
        }

        long end = DateUtility.addToCurrentTimeStamp(durationTime);
        Sanction.SanctionModel sanction = target.banPlayer(reason, end, moderator);
        if (sanction == null) {
            if (author != null) ProxyMessages.sendError(author, Lang.get("punish.error"));
            return;
        }

        CoreAPI.get().getModeratorManager().sendToModerators(TextComponentBuilder.createTextComponent(
                Lang.get("punish.ban.notification", "moderator", SnkPlayer.getPlayer(moderator.getUUID()).getName(), "player",
                        target.getName(), "date", DateUtility.getMessage(end), "reason", reason)));

        ProxiedPlayer onlinePlayer = BungeeCord.getInstance().getPlayer(target.getName());
        if (onlinePlayer != null && onlinePlayer.isConnected()) {
            onlinePlayer.disconnect(sanction.getSancMessage().getTotalTextComponent());
        }
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod.punish;

import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.CoreAPI;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.connection.ProxiedPlayer;

/** {@code /kick <player> <reason>}: disconnects a player. */
public class KickCommand extends PunishCommand {
    /** Create the command. */
    public KickCommand() {
        super("kick", Lang.get("punish.kick.arguments"), 1);
    }

    @Override
    protected SnkOfflinePlayer findTarget(String name) {
        // Only an online player can be kicked
        return CoreAPI.get().getPlayerManager().getPlayer(name);
    }

    @Override
    protected String getTargetNotFoundMessage(String name) {
        return Lang.get("punish.kick.player-not-found", "player", name);
    }

    @Override
    protected String getHierarchyMessage() {
        return Lang.get("punish.kick.no-permission");
    }

    @Override
    protected void punish(ProxiedPlayer player, SnkPlayerModerator moderator, SnkOfflinePlayer target, String[] args, String reason) {
        Sanction.SanctionModel sanction = ((SnkPlayer) target).kickPlayer(reason, moderator);
        if (sanction == null) {
            ProxyMessages.sendError(player, Lang.get("punish.error"));
            return;
        }

        ProxyMessages.send(player, Lang.get("punish.kick.success", "player", target.getName()));

        ProxiedPlayer proxiedTarget = BungeeCord.getInstance().getPlayer(target.getName());
        if (proxiedTarget != null) {
            proxiedTarget.disconnect(sanction.getSancMessage().getTotalTextComponent());
        }
    }
}

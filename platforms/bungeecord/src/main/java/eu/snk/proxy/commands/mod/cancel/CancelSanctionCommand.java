/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod.cancel;

import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.rank.RankList;
import eu.snk.common.CoreAPI;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/**
 * Base of the commands which cancel the current sanction of a player.
 */
public abstract class CancelSanctionCommand extends Command {
    /** Name of the action shown in the messages. */
    private final String action;

    /**
     * Create the command.
     *
     * @param name name of the command
     * @param action name displayed in the syntax
     */
    protected CancelSanctionCommand(String name, String action) {
        super(name);
        this.action = action;
    }

    /**
     * Cancel the sanction.
     *
     * @param target sanctioned player
     * @param moderator moderator who cancels the sanction
     * @return false if there was nothing to cancel
     */
    protected abstract boolean cancel(SnkOfflinePlayer target, SnkPlayerModerator moderator);

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) return;

        SnkPlayerModerator moderator = CoreAPI.get().getModeratorManager().getModerator(sender.getName());
        if (moderator == null || moderator.getSnkPlayer().getRank().getPower() < RankList.MODERATORPLUS.getPower()) {
            ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
            return;
        }

        if (args.length < 1) {
            ProxyMessages.sendError(sender, Lang.get("punish.cancel-usage", "command", this.getName()));
            return;
        }

        SnkOfflinePlayer target = CoreAPI.get().getPlayerManager().getOfflinePlayer(args[0]);
        if (target == null || !target.isExists()) {
            ProxyMessages.sendError(sender, Lang.get("command.player-never-connected"));
            return;
        }

        if (target.isConnected()) target.loadSanction();

        if (this.cancel(target, moderator)) {
            ProxyMessages.send(sender, Lang.get("punish.cancelled", "player", target.getName(), "action", action));
        } else {
            ProxyMessages.sendError(sender, Lang.get("punish.cancel-failed", "action", action.toLowerCase(), "player", target.getName()));
        }
    }
}

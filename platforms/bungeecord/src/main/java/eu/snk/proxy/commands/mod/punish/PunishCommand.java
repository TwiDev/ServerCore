/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod.punish;

import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.utils.DateUtility;
import eu.snk.common.CoreAPI;
import eu.snk.proxy.utils.ProxyMessages;
import eu.snk.proxy.utils.TabCompletions;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.Arrays;
import java.util.Collections;

/**
 * Base of the commands which give a sanction to a player.
 * It checks the permissions, the target and the reason before giving the sanction.
 */
public abstract class PunishCommand extends Command implements TabExecutor {
    /** Value returned by {@link DateUtility#toTimeStamp(String)} when the duration cannot be read. */
    protected static final long INVALID_DURATION = -2L;

    private final String syntax;

    /** Index of the first word of the reason. */
    private final int reasonIndex;

    /**
     * Create the command.
     *
     * @param name name of the command
     * @param syntax arguments displayed in the syntax
     * @param reasonIndex position of the first word of the reason
     */
    protected PunishCommand(String name, String syntax, int reasonIndex) {
        super(name);
        this.syntax = syntax;
        this.reasonIndex = reasonIndex;
    }

    /**
     * Give the sanction once everything has been checked.
     *
     * @param player author of the command
     * @param moderator author of the command, as a moderator
     * @param target player to sanction
     * @param args words typed after the command
     * @param reason reason of the sanction
     */
    protected abstract void punish(
            ProxiedPlayer player, SnkPlayerModerator moderator, SnkOfflinePlayer target, String[] args, String reason);

    /**
     * Find the player to sanction.
     *
     * @param name name typed by the moderator
     * @return the player
     */
    protected SnkOfflinePlayer findTarget(String name) {
        return CoreAPI.get().getPlayerManager().getOfflinePlayer(name);
    }

    /**
     * Explain that the player was not found.
     *
     * @param name name typed by the moderator
     * @return the message
     */
    protected String getTargetNotFoundMessage(String name) {
        return Lang.get("command.player-never-connected");
    }

    /** {@return the message sent when the target has a higher rank than the moderator} */
    protected String getHierarchyMessage() {
        return ProxyMessages.NO_PERMISSION;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) return;
        ProxiedPlayer player = (ProxiedPlayer) sender;

        SnkPlayerModerator moderator = CoreAPI.get().getModeratorManager().getModerator(player.getName());
        if (moderator == null) {
            ProxyMessages.sendError(player, ProxyMessages.NO_PERMISSION);
            return;
        }

        if (args.length <= reasonIndex) {
            ProxyMessages.sendError(player, Lang.get("punish.usage", "command", this.getName(), "arguments", syntax));
            return;
        }

        SnkOfflinePlayer target = findTarget(args[0]);
        if (target == null || !target.isExists()) {
            ProxyMessages.sendError(player, getTargetNotFoundMessage(args[0]));
            return;
        }

        if (target.isConnected()) target.loadSanction();

        if (target.getRank().getPower() >= moderator.getSnkPlayer().getPower()) {
            ProxyMessages.sendError(player, getHierarchyMessage());
            return;
        }

        String reason = String.join(" ", Arrays.copyOfRange(args, reasonIndex, args.length));
        if (reason.contains("{") || reason.contains("}")) {
            ProxyMessages.sendError(player, Lang.get("punish.forbidden-characters"));
            return;
        }

        this.punish(player, moderator, target, args, reason);
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] args) {
        return args.length <= 1 ? TabCompletions.onlinePlayers(commandSender) : Collections.emptySet();
    }
}

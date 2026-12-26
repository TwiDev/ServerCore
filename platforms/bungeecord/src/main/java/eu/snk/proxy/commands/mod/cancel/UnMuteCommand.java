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

/** {@code /unmute <player>}: cancels a mute. */
public class UnMuteCommand extends CancelSanctionCommand {
    /** Create the command. */
    public UnMuteCommand() {
        super("unmute", Lang.get("punish.unmute-action"));
    }

    @Override
    protected boolean cancel(SnkOfflinePlayer target, SnkPlayerModerator moderator) {
        return target.unMute(moderator);
    }
}

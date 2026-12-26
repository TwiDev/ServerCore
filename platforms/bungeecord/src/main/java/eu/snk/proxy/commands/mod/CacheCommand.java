/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.proxy.tasks.CacheTask;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/** {@code /cacheapi savesquad}: saves every squad into the database. */
public class CacheCommand extends Command {
    /** Create the command. */
    public CacheCommand() {
        super("cacheapi");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) return;

        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(sender.getName());
        if (moderator == null) {
            ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
            return;
        }

        if (args.length == 0) {
            ProxyMessages.sendError(sender, Lang.get("cache.usage"));
            return;
        }

        if (args[0].equals("savesquad")) {
            CacheTask.clearSquads();
            sender.sendMessage(Lang.get("cache.squads-cleared"));
        }
    }
}

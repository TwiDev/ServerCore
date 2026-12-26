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
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.proxy.utils.ProxyMessages;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** {@code /stafflist}: lists the connected members of the staff. */
public class StaffListCommand extends Command {
    /** Create the command. */
    public StaffListCommand() {
        super("stafflist");
    }

    @Override
    public void execute(CommandSender sender, String[] strings) {
        if (sender instanceof ProxiedPlayer && SnkAPI.get().getModeratorManager().getModerator(sender.getName()) == null) {
            ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
            return;
        }

        List<SnkPlayer> staff = new ArrayList<>();
        for (SnkServer proxy : SnkAPI.get().getServerManager().getListServer(SnkServerType.PRIVATE)) {
            for (SnkPlayer player : proxy.getPlayerList()) {
                if (player.getPower() >= RankList.GUIDE.getPower()) staff.add(player);
            }
        }
        staff.sort(new StaffComparator());

        sender.sendMessage("");
        sender.sendMessage(Lang.get("staff-list.title", "count", staff.size()));
        sender.sendMessage("");

        for (SnkPlayer player : staff) {
            ProxiedPlayer proxiedPlayer = ProxyServer.getInstance().getPlayer(player.getName());
            if (proxiedPlayer == null || !proxiedPlayer.isConnected()) continue;

            SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(player);
            boolean isMod = moderator != null && moderator.isModeratorMod();
            boolean isVanish = moderator != null && moderator.isVanish();

            sender.sendMessage(Lang.get("staff-list.player", "rank", player.getRank().getPrefix(), "player", player.getName(), "server",
                    proxiedPlayer.getServer().getInfo().getName(), "moderation", isMod ? Lang.get("staff-list.moderation") : "", "vanish",
                    isVanish ? Lang.get("staff-list.vanish") : ""));
        }

        sender.sendMessage("");
    }

    /** Sorts the members of the staff by rank. */
    public static class StaffComparator implements Comparator<SnkPlayer> {
        @Override
        public int compare(SnkPlayer o1, SnkPlayer o2) {
            return Long.compare(o2.getPower(), o1.getPower());
        }
    }
}

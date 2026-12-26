/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod;

import eu.snk.common.database.Database;
import ch.twidev.swiftlogin.api.players.SwiftPlayer;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.utils.DateUtility;
import eu.snk.api.utils.TimerUtils;
import eu.snk.common.CoreAPI;
import eu.snk.proxy.CoreBungee;
import eu.snk.proxy.utils.ProtocolVersion;
import eu.snk.proxy.utils.ProxyMessages;
import eu.snk.proxy.utils.TabCompletions;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** {@code /infos <player> [login|sanctions|ban|mute|kick|warn]}: shows the account, the connections or the sanctions of a player. */
public class InfosCommand extends Command implements TabExecutor {
    private static final String NONE = Lang.get("infos.value-no");

    /** Create the command. */
    public InfosCommand() {
        super("infos");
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
            ProxyMessages.sendError(sender, Lang.get("infos.usage-error"));
            return;
        }

        SnkOfflinePlayer target = SnkAPI.get().getPlayerManager().getOfflinePlayer(args[0]);
        if (!target.isExists()) {
            ProxyMessages.sendError(sender, Lang.get("command.player-never-connected"));
            return;
        }

        if (target.isConnected()) target.loadSanction();

        if (args.length == 1) {
            sendSummary(sender, target);
            return;
        }

        if (args[1].equalsIgnoreCase("login")) {
            if (moderator.getSnkPlayer().getRank().getPower() < RankList.MODERATORPLUS.getPower()) {
                ProxyMessages.sendError(sender, ProxyMessages.NO_PERMISSION);
                return;
            }

            sendLoginInfos(sender, target);
            return;
        }

        if (args[1].equalsIgnoreCase("sanctions")) {
            sendAllSanctions(sender, target);
            return;
        }

        SanctionType sanctionType = SanctionType.getSanctionType(args[1]);
        if (sanctionType != null) {
            printSanction(target.getSanction(sanctionType), (ProxiedPlayer) sender, target.getName(), sanctionType);
        } else {
            sender.sendMessage(new TextComponent(Lang.get("infos.type-usage")));
        }
    }

    private void sendSummary(CommandSender sender, SnkOfflinePlayer target) {
        ProxiedPlayer onlineTarget = target.isConnected() ? BungeeCord.getInstance().getPlayer(target.getName()) : null;

        sender.sendMessage("");
        sender.sendMessage(Lang.get("infos.summary.title"));
        sender.sendMessage("");
        sender.sendMessage(Lang.get("infos.summary.name", "player", target.getName()));
        sender.sendMessage(Lang.get("infos.summary.rank", "rank", target.getRank().getName()));
        sender.sendMessage(Lang.get("infos.summary.uuid", "uuid", target.getUUID()));

        getProfile(target).ifPresent(profile
                -> sender.sendMessage(
                        Lang.get("infos.summary.premium", "value", profile.isPremium() ? Lang.get("infos.value-yes") : NONE)));

        if (onlineTarget != null) {
            sender.sendMessage(Lang.get("infos.summary.version", "version", ProtocolVersion.of(onlineTarget)));
        }

        sender.sendMessage(Lang.get("infos.summary.connected", "value", onlineTarget != null ? Lang.get("infos.value-yes") : NONE));
        sender.sendMessage(Lang.get("infos.summary.money", "amount", target.getSolde()));

        String squadName = target.getScad().equals("none") ? Lang.get("infos.none") : target.getScad();
        sender.sendMessage(Lang.get("infos.summary.squad", "squad", squadName));

        if (onlineTarget != null) {
            sender.sendMessage(Lang.get("infos.summary.server", "server", onlineTarget.getServer().getInfo().getName()));
        }

        sender.sendMessage(Lang.get("infos.summary.state", "banned", target.isBan() ? Lang.get("infos.check") : Lang.get("infos.cross"),
                "muted", target.isMute() ? Lang.get("infos.check") : Lang.get("infos.cross")));
        sender.sendMessage("");
    }

    private void sendLoginInfos(CommandSender sender, SnkOfflinePlayer target) {
        sender.sendMessage("");
        sender.sendMessage(Lang.get("infos.login.title"));
        sender.sendMessage("");
        sender.sendMessage(Lang.get("infos.summary.name", "player", target.getName()));

        getProfile(target).ifPresent(profile -> {
            sender.sendMessage(Lang.get("infos.login.last-address", "address", profile.getLastAddress()));
            sender.sendMessage(Lang.get("infos.login.first-address", "address", profile.getFirstAddress()));
            sender.sendMessage(Lang.get("infos.login.last-connection", "date", formatDate(profile.getRecentSeen())));
            sender.sendMessage(Lang.get("infos.login.first-connection", "date", formatDate(profile.getFirstSeen())));

            List<TextComponent> names = findSameAddressAccounts(profile);
            if (names.isEmpty()) {
                sender.sendMessage(Lang.get("infos.login.no-shared-address"));
            } else {
                names.add(0, new TextComponent(Lang.get("infos.login.shared-address")));
                sender.sendMessage(names.toArray(new TextComponent[0]));
            }

            sender.sendMessage("");
        });
    }

    private List<TextComponent> findSameAddressAccounts(SwiftPlayer profile) {
        List<TextComponent> names = new ArrayList<>();
        for (String playerName : Database.players().findNamesByAddress(profile.getLastAddress())) {
            if (playerName.equals(profile.getRecentName())) continue;

            TextComponent name = new TextComponent(Lang.get("infos.login.account", "player", playerName));
            name.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new ComponentBuilder(Lang.get("infos.login.account-hover", "player", playerName)).create()));
            name.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/infos " + playerName));
            names.add(name);
        }

        return names;
    }

    private static Optional<SwiftPlayer> getProfile(SnkOfflinePlayer target) {
        return CoreBungee.getInstance().getSwiftLogin().getProfileManager().getProfileByName(target.getName());
    }

    private static String formatDate(long timestamp) {
        int elapsedSeconds = Math.toIntExact((System.currentTimeMillis() - timestamp) / 1000L);

        return Lang.get("infos.date", "date", new SimpleDateFormat("dd-MM-yyyy kk:mm:ss").format(new Date(timestamp)), "elapsed",
                TimerUtils.getTimeCooldown(elapsedSeconds));
    }

    private void sendAllSanctions(CommandSender sender, SnkOfflinePlayer target) {
        sender.sendMessage(new TextComponent(Lang.get("infos.sanctions.title")));

        List<Sanction.SanctionModel> sanctions = new ArrayList<>();
        for (SanctionType type : SanctionType.values()) {
            sanctions.addAll(target.getSanction(type));
        }

        if (sanctions.isEmpty()) {
            sender.sendMessage(Lang.get("infos.sanctions.none"));
            return;
        }

        sanctions.sort(new SanctionComparator());
        for (int i = 0; i < sanctions.size(); i++) {
            sender.sendMessage(describe(sanctions.get(i), sanctions.size() - i, true));
        }

        sendSanctionCount(sender, sanctions.size(), target.getName());
    }

    /** Sorts the sanctions from the oldest to the most recent. */
    public static class SanctionComparator implements Comparator<Sanction.SanctionModel> {
        @Override
        public int compare(Sanction.SanctionModel o1, Sanction.SanctionModel o2) {
            return Integer.compare(o1.getSanctionID(), o2.getSanctionID());
        }
    }

    /**
     * Show the sanctions of one type.
     *
     * @param sanctionModels sanctions to show, the most recent first
     * @param asker moderator who reads them
     * @param target name of the sanctioned player
     * @param sanctionType type of sanction
     */
    public void printSanction(List<Sanction.SanctionModel> sanctionModels, ProxiedPlayer asker, String target, SanctionType sanctionType) {
        if (sanctionModels.isEmpty()) {
            asker.sendMessage(Lang.get("infos.sanctions.none"));
            return;
        }

        asker.sendMessage(new TextComponent(Lang.get("infos.sanctions.type-title", "type", sanctionType.getDisplayName())));
        for (int i = sanctionModels.size() - 1; i >= 0; i--) {
            asker.sendMessage(describe(sanctionModels.get(i), sanctionModels.size() - i, false));
        }

        sendSanctionCount(asker, sanctionModels.size(), target);
    }

    private static void sendSanctionCount(CommandSender sender, int count, String target) {
        sender.sendMessage(new TextComponent(Lang.get("infos.sanctions.footer", "count", count, "player", target)));
    }

    private static TextComponent describe(Sanction.SanctionModel sanction, int number, boolean withType) {
        TextComponentBuilder tcb = TextComponentBuilder.createTextComponent(Lang.get("infos.sanctions.number", "number", number));

        tcb.appendNewComponentBuilder(Lang.get("infos.sanctions.id", "id", sanction.getSanctionID()));
        if (withType) {
            tcb.appendNewComponentBuilder(Lang.get("infos.sanctions.type", "type", sanction.getSanctionType().getDisplayName()));
        }
        tcb.appendNewComponentBuilder(Lang.get("infos.sanctions.moderator", "moderator", getOriginName(sanction.getAuthorID())));
        tcb.appendNewComponentBuilder(Lang.get("infos.sanctions.date", "date", formatCreationDate(sanction)));
        tcb.appendNewComponentBuilder(Lang.get("infos.sanctions.until", "date", DateUtility.getMessage(sanction.getEndTS())));
        tcb.appendNewComponentBuilder(Lang.get("infos.sanctions.reason", "reason", sanction.getReason()));
        tcb.appendNewComponentBuilder(
                Lang.get("infos.sanctions.cancelled", "value", sanction.isCancelled() ? getOriginName(sanction.getCanceller()) : NONE));

        return tcb.getActualTextComponent();
    }

    private static String formatCreationDate(Sanction.SanctionModel sanction) {
        long date = sanction.getCreationTS();

        return date >= 0 ? DateUtility.getMessage(date) : Lang.get("infos.sanctions.unknown-date");
    }

    private static String getOriginName(UUID uuid) {
        return CoreAPI.get().getPlayerManager().getOfflinePlayer(uuid).getName();
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] args) {
        return TabCompletions.onlinePlayers(commandSender);
    }
}

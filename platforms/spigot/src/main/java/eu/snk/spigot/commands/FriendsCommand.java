/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands;

import eu.snk.common.database.Database;
import eu.snk.api.SnkAPI;
import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.players.NetworkOfflinePlayer;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.relationships.RelationshipManager;
import eu.snk.common.database.model.RelationshipTemplate;
import eu.snk.common.utils.Notification;
import eu.snk.common.utils.TPRequest;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.util.MessageUtils;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/** {@code /f <add|accept|refuse|remove|list|join|settings>}: manages the friends. */
@CommandInfo(name = "friends", cooldown = 0L, aliases = {"f", "friend", "amis"})
public class FriendsCommand extends CommandBuilder {
    private static final int FRIENDS_PER_PAGE = 10;

    /** Seconds to wait before sending another request to the same player. */
    private static final int REQUEST_COOLDOWN = 20;

    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public FriendsCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] args) {
        Player player = (Player) commandSender;
        if (args.length == 0) {
            sendHelp(player);
            return;
        }

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

        switch (args[0]) {
            case "add":
                withTarget(player, args, Lang.get("friends.offline"), target -> addFriend(player, snkPlayer, target));
                break;
            case "accept":
                withTarget(player, args, Lang.get("friends.unknown-player"), target -> acceptFriend(player, snkPlayer, target));
                break;
            case "refuse":
                withTarget(player, args, Lang.get("friends.unknown-player"), target -> refuseFriend(player, snkPlayer, target));
                break;
            case "remove":
                withTarget(player, args, Lang.get("friends.unknown-player"), target -> removeFriend(player, snkPlayer, target));
                break;
            case "join":
                withTarget(player, args, Lang.get("friends.unknown-player"), target -> joinFriend(player, snkPlayer, target));
                break;
            case "list":
                Bukkit.getScheduler().runTaskAsynchronously(CoreSpigot.getInstance(), () -> sendFriends(player, snkPlayer));
                break;
            default:
                sendHelp(player);
        }
    }

    /**
     * Find the player given in the arguments, then run the action if he exists.
     */
    private void withTarget(Player player, String[] args, String notFoundMessage, Consumer<SnkOfflinePlayer> action) {
        if (args.length != 2) {
            sendError(player, Lang.get("friends.usage", "command", args[0]));
            return;
        }

        SnkOfflinePlayer target = SnkAPI.get().getPlayerManager().getOfflinePlayer(args[1]);
        if (!target.isExists()) {
            sendError(player, notFoundMessage);
            return;
        }

        action.accept(target);
    }

    private static void sendError(Player player, String message) {
        player.sendMessage(Lang.get("friends.error", "message", message));
    }

    private void addFriend(Player player, SnkPlayer snkPlayer, SnkOfflinePlayer target) {
        if (snkPlayer.getRelationships().containsValue(target.getName())) {
            sendError(player, Lang.get("friends.already-friends"));
            return;
        }

        RelationshipManager relationshipManager = RelationshipManager.getInstance();
        int id = Database.relationships().findOrCreate(snkPlayer, target).getId();

        if (relationshipManager.getRequests().containsKey(id)) {
            sendError(player,
                    Lang.get("friends.cooldown", "seconds", Math.round(relationshipManager.getRequests().remainTimeToLive(id) / 1000f)));
            return;
        }

        relationshipManager.setCooldown(id, target, REQUEST_COOLDOWN);

        if (target instanceof SnkPlayer) {
            sendRequest(id, snkPlayer.getName(), (SnkPlayer) target);
        }

        player.sendMessage(Lang.get("friends.request-sent", "player", target.getName()));
    }

    private void sendRequest(int id, String authorName, SnkPlayer target) {
        if (!target.getWaitingRelationships().containsKey(id)) {
            target.addRelationships(id, authorName, RelationshipTemplate.PENDING);
        }

        MessageUtils.MessageButton[] buttons = {new MessageUtils.MessageButton(Lang.get("friends.request.accept"),
                                                        Lang.get("friends.request.accept-hover", "player", authorName),
                                                        new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/f accept " + authorName)),
                new MessageUtils.MessageButton(Lang.get("friends.request.refuse"),
                        Lang.get("friends.request.refuse-hover", "player", authorName),
                        new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/f refuse " + authorName))};

        MessageUtils.sendNetworkParagraphMessage(target, Lang.get("friends.title"), Lang.get("friends.request.subtitle"), buttons,
                Lang.get("friends.request.message", "player", authorName));

        Redis.publishJson(RedisTopics.NETWORK_NOTIFICATIONS,
                new Notification(
                        target.getName(), Lang.get("friends.request.toast", "player", authorName), Lang.get("notification.title"), "bell"));
    }

    private void acceptFriend(Player player, SnkPlayer snkPlayer, SnkOfflinePlayer target) {
        RelationshipTemplate relationship = findRequest(player, snkPlayer, target);
        if (relationship == null) return;

        int id = relationship.getId();
        relationship.accept();
        RelationshipManager.getInstance().remove(id);

        if (target instanceof SnkPlayer) {
            SnkPlayer onlineTarget = (SnkPlayer) target;

            onlineTarget.removeWaitingRelationship(id);
            onlineTarget.addRelationships(id, snkPlayer.getName(), RelationshipTemplate.FRIENDS);
            onlineTarget.sendMessage(Lang.get("friends.accepted-by", "player", snkPlayer.getName()));
        }

        snkPlayer.removeWaitingRelationship(id);
        snkPlayer.addRelationships(id, target.getName(), RelationshipTemplate.FRIENDS);
        player.sendMessage(Lang.get("friends.accepted", "player", target.getName()));
    }

    private void refuseFriend(Player player, SnkPlayer snkPlayer, SnkOfflinePlayer target) {
        RelationshipTemplate relationship = findRequest(player, snkPlayer, target);
        if (relationship == null) return;

        int id = relationship.getId();
        Database.relationships().delete(id);
        RelationshipManager.getInstance().remove(id);

        if (target instanceof SnkPlayer) {
            SnkPlayer onlineTarget = (SnkPlayer) target;

            onlineTarget.removeWaitingRelationship(id);
            onlineTarget.sendMessage(Lang.get("friends.refused-by", "player", snkPlayer.getName()));
        }

        snkPlayer.removeWaitingRelationship(id);
        player.sendMessage(Lang.get("friends.refused", "player", target.getName()));
    }

    /**
     * Find the friend request sent by the target to the player.
     */
    private RelationshipTemplate findRequest(Player player, SnkPlayer snkPlayer, SnkOfflinePlayer target) {
        RelationshipTemplate relationship = snkPlayer.getWaitingRelationships().containsValue(target.getName())
                ? Database.relationships().findRequest(target.getUUID(), snkPlayer.getUUID()).orElse(null)
                : null;

        if (relationship == null) {
            sendError(player, Lang.get("friends.no-request"));
        }

        return relationship;
    }

    private void removeFriend(Player player, SnkPlayer snkPlayer, SnkOfflinePlayer target) {
        RelationshipTemplate relationship = snkPlayer.getRelationships().containsValue(target.getName())
                ? Database.relationships().findBetween(target.getUUID(), snkPlayer.getUUID()).orElse(null)
                : null;
        if (relationship == null) {
            sendError(player, Lang.get("friends.not-friends"));
            return;
        }

        int id = relationship.getId();
        Database.relationships().delete(id);
        snkPlayer.removeRelationship(id);

        if (target instanceof SnkPlayer) {
            SnkPlayer onlineTarget = (SnkPlayer) target;

            onlineTarget.removeRelationship(id);
            onlineTarget.sendMessage(Lang.get("friends.removed-by", "player", player.getName()));
        }

        player.sendMessage(Lang.get("friends.removed", "player", target.getName()));
    }

    private void joinFriend(Player player, SnkPlayer snkPlayer, SnkOfflinePlayer target) {
        if (!(target instanceof SnkPlayer)) {
            sendError(player, Lang.get("friends.unknown-player"));
            return;
        }

        if (!snkPlayer.getRelationships().containsValue(target.getName())) {
            sendError(player, Lang.get("friends.not-friends"));
            return;
        }

        String serverName = ((SnkPlayer) target).getCurrentServer();
        if (!serverName.startsWith("World")) {
            sendError(player, Lang.get("friends.not-in-game"));
            return;
        }

        player.sendMessage(Lang.get("proxy.connecting", "server", serverName));
        Redis.publishJson(RedisTopics.CONNECT_TO_SERVER, new TPRequest(player.getName(), null, serverName));
    }

    /**
     * Send the first page of friends: the most recent ones, online friends first.
     */
    private void sendFriends(Player player, SnkPlayer snkPlayer) {
        Map<Integer, String> relationships = new TreeMap<>(Comparator.reverseOrder());
        relationships.putAll(snkPlayer.getRelationships());

        int pages = Math.max(1, (int) Math.ceil(relationships.size() / (double) FRIENDS_PER_PAGE));

        player.sendMessage(" ");
        player.sendMessage(Lang.get("friends.list.title", "pages", pages));
        player.sendMessage(" ");

        if (relationships.isEmpty()) {
            player.sendMessage(Lang.get("friends.list.empty"));
            player.sendMessage(" ");
            return;
        }

        relationships.entrySet()
                .stream()
                .limit(FRIENDS_PER_PAGE)
                .map(entry -> new SimpleFriend(entry.getKey(), entry.getValue()))
                .sorted(new FriendComparator())
                .forEach(friend -> {
                    SnkOfflinePlayer friendPlayer = friend.getSnkOfflinePlayer();
                    player.sendMessage(Lang.get("friends.list.friend", "status",
                            friend.exists() ? Lang.get("friends.list.online") : Lang.get("friends.list.offline"), "rank",
                            friendPlayer.getRank().getPrefix(), "player", friendPlayer.getName()));
                });

        player.sendMessage(" ");
    }

    /** Friend displayed in the list. */
    public static class SimpleFriend {
        private final int id;
        private final String name;
        private final SnkOfflinePlayer snkOfflinePlayer;
        /** True if the friend is online. */
        private final boolean exists;

        /**
         * Read a friend.
         *
         * @param id identifier of the relationship
         * @param name name of the friend
         */
        public SimpleFriend(int id, String name) {
            this.id = id;
            this.name = name;

            SnkPlayer onlinePlayer = SnkPlayer.getPlayer(name);
            this.snkOfflinePlayer = onlinePlayer != null ? onlinePlayer : new NetworkOfflinePlayer(name, false);
            this.exists = snkOfflinePlayer.isExists() && snkOfflinePlayer.isConnected();
        }

        /** {@return the friend, connected or not} */
        public SnkOfflinePlayer getSnkOfflinePlayer() {
            return snkOfflinePlayer;
        }

        /** {@return the identifier of the relationship} */
        public int getId() {
            return id;
        }

        /** {@return the name of the friend} */
        public String getName() {
            return name;
        }

        /** {@return if the friend is connected} */
        public boolean exists() {
            return exists;
        }
    }

    /** Places the connected friends first. */
    public static class FriendComparator implements Comparator<SimpleFriend> {
        @Override
        public int compare(SimpleFriend o1, SimpleFriend o2) {
            // Online friends first
            return Boolean.compare(o2.exists(), o1.exists());
        }
    }

    /**
     * Show the list of the sub commands.
     *
     * @param player player who reads it
     */
    public void sendHelp(Player player) {
        player.sendMessage(" ");
        player.sendMessage(Lang.get("friends.help.title"));
        player.sendMessage(" ");
        player.sendMessage(Lang.get("friends.help.add"));
        player.sendMessage(Lang.get("friends.help.accept"));
        player.sendMessage(Lang.get("friends.help.refuse"));
        player.sendMessage(Lang.get("friends.help.remove"));
        player.sendMessage(Lang.get("friends.help.settings"));
        player.sendMessage(Lang.get("friends.help.join"));
        player.sendMessage(Lang.get("friends.help.list"));
        player.sendMessage("");
    }
}

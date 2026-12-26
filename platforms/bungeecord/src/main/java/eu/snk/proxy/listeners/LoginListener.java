/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.listeners;

import ch.twidev.swiftlogin.api.event.SwiftEventHandler;
import ch.twidev.swiftlogin.api.event.SwiftListener;
import ch.twidev.swiftlogin.api.event.events.PlayerAuthenticatedEvent;
import ch.twidev.swiftlogin.api.event.events.PlayerJoinMainServerEvent;
import ch.twidev.swiftlogin.api.players.SwiftPlayer;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.limbo.LimboRequest;
import eu.snk.api.limbo.LimboRequestPriority;
import eu.snk.api.limbo.LimboType;
import eu.snk.api.moderators.ModeratorManager;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.utils.DateUtility;
import eu.snk.common.moderator.NetworkModeratorManager;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.PlayerManager;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.servers.Server;
import eu.snk.proxy.CoreBungee;
import eu.snk.proxy.balancer.ServerBalancers;
import eu.snk.proxy.utils.Motd;
import eu.snk.proxy.utils.ProtocolVersion;
import lombok.Getter;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.event.ServerDisconnectEvent;
import net.md_5.bungee.api.event.ServerSwitchEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.event.EventPriority;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/** Follows the players from their connection to their departure: identity, sanctions, rank, version, chat and save. */
public class LoginListener implements Listener, SwiftListener {
    private static final Logger LOGGER = Logger.getLogger(LoginListener.class.getSimpleName());

    private static final String TITLE = Lang.get("login.title");

    private static final String ALLOWED_CHARS = " abcdefghijklmnopqrstuvwxyz0123456789éèà$èêçôîâöäü¨<>&!_.;,/*-+^`'\"@#[]{}%?:°~()=";

    /** Only object of this class. */
    @Getter private static LoginListener instance;

    /** MOTD defined by the staff in redis, or null to use the default one. */
    private String motdTitle = null;
    private String motdSubtitle = null;

    /** Create the listener and read the description of the server. */
    public LoginListener() {
        instance = this;

        this.updateMotd();

        Redis.client().getTopic(RedisTopics.MOTD_UPDATE).addListener(Integer.class, (charSequence, s) -> { updateMotd(); });
    }

    /** Read again the description displayed in the list of the servers. */
    public void updateMotd() {
        this.motdTitle = readMotd("snkfrance:motd:title");
        this.motdSubtitle = readMotd("snkfrance:motd:subtitle");
    }

    private static String readMotd(String key) {
        Object value = Redis.client().getBucket(key).get();
        if (value == null || value.toString().equals("none")) return null;

        return value.toString().replace("&", "§");
    }

    /**
     * Remember that the player has just logged in.
     *
     * @param event successful login
     */
    @SwiftEventHandler
    public void onLogin(PlayerAuthenticatedEvent<ProxiedPlayer> event) {
        ServerBalancers.DIRECT_PLAYERS.put(event.getPlayer(), 0);
    }

    /**
     * Send the player to the limbo or to a server after his login.
     *
     * @param event end of the login
     */
    @SwiftEventHandler
    public void onServer(PlayerJoinMainServerEvent<ProxiedPlayer> event) {
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(event.getSwiftPlayer().getRecentName());

        if (snkPlayer == null) {
            event.setCancelled(true);
            event.getPlayer().disconnect(Lang.get("login.not-synchronized"));
            return;
        }

        ProxyServer.getInstance().getScheduler().schedule(CoreBungee.getInstance(), () -> {
            Redis.publishJson(RedisTopics.LIMBO_REQUESTS,
                    new LimboRequest(snkPlayer.getName(), snkPlayer.getUUID(), LimboType.QUEUE, ServerBalancers.LOBBY_BALANCER,
                            LimboRequestPriority.NORMAL));
        }, 1000, TimeUnit.MILLISECONDS);
    }

    /**
     * Fill the line of the network in the list of the servers.
     *
     * @param event request of a player
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onServerPing(ProxyPingEvent event) {
        event.getResponse().getPlayers().setMax(500);

        if (event.getConnection().getVersion() < ProtocolVersion.MINECRAFT_1_17_1.toInt()) {
            event.getResponse().setDescription(Motd.OUTDATED_TITLE + "\n" + Motd.OUTDATED_SUBTITLE);
            event.getResponse().setVersion(
                    new ServerPing.Protocol(Lang.get("motd.version-name"), ProtocolVersion.MINECRAFT_1_17_1.toInt()));
            event.getResponse().getPlayers().setSample(
                    new ServerPing.PlayerInfo[] {new ServerPing.PlayerInfo(Lang.get("motd.version-hint"), UUID.randomUUID())});
        } else {
            String title = motdTitle == null ? Motd.DEFAULT_TITLE : motdTitle;
            String subtitle = motdSubtitle == null ? Motd.DEFAULT_SUBTITLE : motdSubtitle;
            event.getResponse().setDescription(title + "\n" + subtitle);
            event.getResponse().getPlayers().setSample(
                    new ServerPing.PlayerInfo[] {new ServerPing.PlayerInfo(Lang.get("motd.welcome"), UUID.randomUUID()),
                            new ServerPing.PlayerInfo(" ", UUID.randomUUID()),
                            new ServerPing.PlayerInfo(Lang.get("motd.more-information"), UUID.randomUUID()),
                            new ServerPing.PlayerInfo(Lang.get("motd.link"), UUID.randomUUID())});
        }
    }

    /**
     * Forget the moderators who were watching the player.
     *
     * @param event disconnection from a server
     */
    @EventHandler
    public void onServerDisconnect(ServerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

        if (snkPlayer != null) clearModerationTarget(player, snkPlayer.getUUID());
    }

    /**
     * Forget the target of a moderator who leaves, and warn the moderators who were watching the player.
     */
    private static void clearModerationTarget(ProxiedPlayer player, UUID uuid) {
        ModeratorManager moderatorManager = SnkAPI.get().getModeratorManager();

        SnkPlayerModerator selfModerator = moderatorManager.getModerator(uuid);
        if (selfModerator != null && selfModerator.hasCible()) {
            selfModerator.setCible("none");
        }

        for (Map.Entry<String, String> entry : NetworkModeratorManager.getRawMap().entrySet()) {
            SnkPlayerModerator moderator = moderatorManager.getModerator(UUID.fromString(entry.getKey()));
            if (moderator == null || !moderator.getCible().equals(player.getName())) continue;

            ProxiedPlayer proxiedModerator = ProxyServer.getInstance().getPlayer(entry.getValue());
            if (proxiedModerator == null || !proxiedModerator.isConnected()) continue;

            moderator.setCible("none");
            proxiedModerator.sendMessage(Lang.get("moderation.target-left", "player", player.getName()));

            TextComponent follow = new TextComponent(Lang.get("moderation.follow"));
            follow.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mod stp " + player.getName()));
            proxiedModerator.sendMessage(ChatMessageType.CHAT, follow);
        }
    }

    /**
     * Load the player and refuse him if he is banned, if the network is full or if his version is not supported.
     *
     * @param e connection to the network
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PostLoginEvent e) {
        ProxiedPlayer player = e.getPlayer();

        if (SnkAPI.get().getPlayerManager().isLoadedPlayer(player.getUniqueId())) {
            player.disconnect(createRefusal(Lang.get("login.uuid-already-used")));
            return;
        }

        SnkPlayer networkPlayer = SnkAPI.get().getPlayerManager().initPlayer(
                CoreBungee.getInstance().getSwiftLogin(), player.getName(), player.getUniqueId());

        networkPlayer.loadSanction();
        Sanction.SanctionModel ban = networkPlayer.getLastSanction(SanctionType.BAN);
        if (ban != null && ban.isEffective()) {
            player.disconnect(ban.getSancMessage().getTotalTextComponent());
            return;
        }

        SnkServer server = CoreBungee.getInstance().getApi().getServer();
        if (server.countOnlinePlayers() >= server.getMaxPlayers() && networkPlayer.getPower() < RankList.PREMIUM.getPower()) {
            player.disconnect(new TextComponent(Lang.get("login.server-full", "title", TITLE)));
            return;
        }

        if (networkPlayer.getPower() >= RankList.MODERATOR.getPower()) {
            SnkAPI.get().getModeratorManager().loadModerator(networkPlayer);
        }

        if (networkPlayer.getPower() < server.getPowerAccess() && !Redis.client().getList("whitelist").contains(networkPlayer.getName())) {
            player.disconnect(createRefusal(Lang.get("login.no-permission")));
            return;
        }

        int version = player.getPendingConnection().getVersion();
        if (version != ProtocolVersion.MINECRAFT_1_17_1.toInt()) {
            player.disconnect(createRefusal(Lang.get("login.wrong-version")));
            return;
        }

        LOGGER.info("Player " + player.getName() + " loaded with version " + version);
        SnkAPI.get().getServer().setPlayerInServer(networkPlayer);
    }

    private static TextComponent createRefusal(String reason) {
        return new TextComponent(Lang.get("login.refused", "title", TITLE, "reason", reason));
    }

    /**
     * Refuse the player if the server is full, closed or reserved for a higher rank.
     *
     * @param event connection to a server
     */
    @EventHandler
    public void onServerJoin(ServerConnectEvent event) {
        ProxiedPlayer proxiedPlayer = event.getPlayer();
        ServerInfo serverInfo = event.getTarget();

        SnkServer server = SnkAPI.get().getServerManager().getServer(serverInfo.getName());
        if (server == null || server.getServerType() == SnkServerType.AUTH || server.getServerType() == SnkServerType.LOBBY) return;

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(proxiedPlayer.getName());
        if (snkPlayer == null) return;

        long playerPower = snkPlayer.getPower();

        if (server.getPowerAccess() > playerPower) {
            refuseConnection(event, Lang.get("login.server-no-permission"));
            return;
        }

        if (server.isInMaintenance() && playerPower < RankList.MODERATOR.getPower()) {
            refuseConnection(event, Lang.get("login.server-maintenance"));
            return;
        }

        if (playerPower >= RankList.GUIDE.getPower()) return;

        boolean hasPremiumSlots = playerPower >= RankList.PREMIUM.getPower() && server.getServerType() == SnkServerType.MAIN;
        int slots = server.getMaxPlayers() + (hasPremiumSlots ? Server.PREMIUM_SLOTS : 0);

        if (serverInfo.getPlayers().size() >= slots) {
            refuseConnection(event, Lang.get("login.server-slots"));
        }
    }

    private static void refuseConnection(ServerConnectEvent event, String message) {
        event.setCancelled(true);
        event.getPlayer().sendTitle(ProxyServer.getInstance()
                        .createTitle()
                        .title(new TextComponent(Lang.get("login.refused-title")))
                        .subTitle(new TextComponent(Lang.get("login.refused-subtitle"))));
        event.getPlayer().sendMessage(message);
    }

    /**
     * Count the players of a server from a rank.
     *
     * @param serverInfo server to read
     * @param power minimum power
     * @return the number of players
     */
    public long countPoweredPlayers(ServerInfo serverInfo, int power) {
        return serverInfo.getPlayers()
                .stream()
                .filter(player -> {
                    SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

                    return snkPlayer != null && snkPlayer.getPower() >= power;
                })
                .count();
    }

    /**
     * Remove the player from the list of his previous server.
     *
     * @param e change of server
     */
    @EventHandler
    public void onServerSwitch(ServerSwitchEvent e) {
        if (e.getFrom() == null) return;

        SnkPlayer networkPlayer = SnkPlayer.getPlayer(e.getPlayer().getName());
        SnkServer previousServer = SnkAPI.get().getServerManager().getServer(e.getFrom().getName());

        if (networkPlayer != null && previousServer != null) {
            previousServer.removePlayerInServer(networkPlayer.getUUID());
        }
    }

    /** Last mute of each player who sent a message, or null if he has never been muted. */
    public static final HashMap<ProxiedPlayer, Sanction.SanctionModel> mute = new HashMap<>();

    /**
     * Block the messages of the muted players and the commands which are not allowed.
     *
     * @param chatEvent message or command
     */
    @EventHandler
    public void playerMessage(ChatEvent chatEvent) {
        if (!(chatEvent.getSender() instanceof ProxiedPlayer)) return;
        ProxiedPlayer player = (ProxiedPlayer) chatEvent.getSender();

        if (chatEvent.getMessage().toLowerCase().chars().anyMatch(character -> ALLOWED_CHARS.indexOf(character) == -1)) {
            player.sendMessage(Lang.get("chat.invalid-message"));
            chatEvent.setCancelled(true);
            return;
        }

        if (chatEvent.isCommand()) return;

        Sanction.SanctionModel sanction = getCurrentMute(player);
        if (sanction != null) {
            player.sendMessage(new TextComponent(Lang.get("chat.muted", "date", DateUtility.getMessage(sanction.getEndTS()))));
            chatEvent.setCancelled(true);
        }
    }

    /**
     * Get the current mute of a player. The database is only read for his first message.
     */
    private static Sanction.SanctionModel getCurrentMute(ProxiedPlayer player) {
        if (!mute.containsKey(player)) {
            SnkPlayer networkPlayer = SnkPlayer.getPlayer(player.getName());
            if (networkPlayer == null) return null;

            networkPlayer.loadSanction();
            mute.put(player, networkPlayer.getLastSanction(SanctionType.MUTE));
        }

        Sanction.SanctionModel sanction = mute.get(player);
        if (sanction != null && !sanction.isEffective()) {
            mute.remove(player);
            return null;
        }

        return sanction;
    }

    /**
     * Save the player when he leaves. If he was on a game server, the save waits until this server has sent his inventory.
     *
     * @param e disconnection from the network
     */
    @EventHandler
    public void onPlayerDisconnect(PlayerDisconnectEvent e) {
        ProxiedPlayer player = e.getPlayer();
        mute.remove(player);

        SwiftPlayer user = CoreBungee.getInstance().getSwiftPlayer(player.getName());
        if (user == null) return;

        UUID uuid = user.isPremium() ? user.getPremiumId() : user.getUniqueId();
        NetworkPlayer networkPlayer = new NetworkPlayer(uuid);

        clearModerationTarget(player, uuid);
        Redis.client().getList("pack/list").remove(uuid.toString());
        SnkAPI.get().getServer().removePlayerInServer(uuid);

        if (player.getServer() != null && player.getServer().getInfo() != null) {
            String serverName = player.getServer().getInfo().getName();

            SnkServer server = SnkAPI.get().getServerManager().getServer(serverName);
            if (server != null) server.removePlayerInServer(uuid);

            if (serverName.startsWith("World") || serverName.startsWith("Dev")) {
                // The game server must save the inventory first: the data is cleared by CoreBungee after its answer
                PlayerManager.getQueuedDisconnectPlayers().put(uuid, 0);
                return;
            }
        }

        networkPlayer.clearPlayer();
    }

    /**
     * Refuse a second connection with the same name.
     *
     * @param event connection before the login
     */
    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        if (BungeeCord.getInstance().getPlayer(event.getConnection().getName()) != null) {
            event.setCancelReason(createRefusal(Lang.get("login.name-already-used")));
            event.setCancelled(true);
        }
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.balancer;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.limbo.LimboRequest;
import eu.snk.api.limbo.LimboType;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerPlayer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.servers.Server;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.event.ServerConnectedEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.event.EventPriority;

import java.net.InetSocketAddress;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Shares the players between the servers of the same kind.
 *
 * <p>Each {@link ServerBalancer} is a virtual server: when a player joins it, he is sent to the open server with the fewest players.
 */
public class ServerBalancers implements Listener {
    /** Virtual server which redirects the players to the lobby with the fewest players. */
    public static final String LOBBY_BALANCER = "LobbyBalancer";

    private static final TextComponent NO_SERVER_FOUND = new TextComponent(Lang.get("proxy.no-server-found"));

    private static final int BALANCER_PLAYERS_LIMIT = 1000;

    /** Players who have just logged in, and go to the game without visiting the lobby. */
    public static final Cache<ProxiedPlayer, Integer> DIRECT_PLAYERS =
            CacheBuilder.newBuilder().expireAfterWrite(30, TimeUnit.SECONDS).build();

    private static final Map<String, ServerBalancer> currentBalancers = new HashMap<>();

    /** Address of the virtual servers. Nothing listens there. */
    public static final ServerIP SERVER_IP = new ServerIP("127.0.0.1", 65534);

    /** Create the virtual servers. */
    public void initBalancers() {
        for (ServerBalancer value : ServerBalancer.values()) {
            final String serverName = value.getServerType().getName() + "Balancer";

            ProxyServer.getInstance().getServers().put(serverName,
                    ProxyServer.getInstance().constructServerInfo(
                            serverName, new InetSocketAddress(SERVER_IP.getIp(), SERVER_IP.getPort()), "", false));

            if (value == ServerBalancer.LOBBY) {
                SnkAPI.get().getServerManager().initServer(serverName, SERVER_IP, SnkServerType.QUEUE, BALANCER_PLAYERS_LIMIT);
            }

            currentBalancers.put(serverName, value);
        }

        Redis.subscribeJson(Redis.client(), Server.SERVER_PLAYERS_TOPIC, SnkServerPlayer.class, this::onPlayerMoved);
    }

    /**
     * Update the players of the balancers when a player joins or leaves one of their servers.
     */
    private void onPlayerMoved(SnkServerPlayer update) {
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(update.getPlayerUUID());
        SnkServer server = SnkAPI.get().getServerManager().getServer(update.getServerName());
        if (server == null || snkPlayer == null || server.getServerType() == SnkServerType.QUEUE) return;

        currentBalancers.forEach((balancerName, serverBalancer) -> {
            if (serverBalancer.getServerType() != server.getServerType()) return;

            SnkServer balancer = SnkAPI.get().getServerManager().getServer(balancerName);
            if (balancer == null) return;

            if (update.getPlayerUpdateType() == SnkServerPlayer.PlayerUpdateType.ADD) {
                balancer.setPlayerInServer(snkPlayer);
            } else {
                balancer.removePlayerInServer(snkPlayer.getUUID());
            }
        });
    }

    /**
     * Send the player to a real server if he is on a virtual one.
     *
     * @param event connection of the player
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onConnect(ServerConnectedEvent event) {
        ServerInfo serverInfo = event.getServer().getInfo();
        ServerBalancer balancer = currentBalancers.get(serverInfo.getName());

        if (balancer != null) redirect(event.getPlayer(), serverInfo, balancer);
    }

    /**
     * Send the player to a real server when he asks for a virtual one.
     *
     * @param event connection of the player
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(ServerConnectEvent event) {
        ServerInfo serverInfo = event.getTarget();
        ServerBalancer balancer = currentBalancers.get(serverInfo.getName());
        if (balancer == null) return;

        if (event.isCancelled()) {
            rejectPlayer(event.getPlayer(), balancer);
            return;
        }

        event.setCancelled(true);
        redirect(event.getPlayer(), serverInfo, balancer);
    }

    /**
     * Send a player to the best real server.
     *
     * @param player player to move
     * @param serverInfo virtual server that he asked for
     * @param serverBalancer kind of virtual server
     */
    public void redirect(ProxiedPlayer player, ServerInfo serverInfo, ServerBalancer serverBalancer) {
        if (serverBalancer == ServerBalancer.QUEUE && DIRECT_PLAYERS.asMap().containsKey(player)) {
            if (!joinGameServer(player)) {
                this.redirect(player, serverInfo, ServerBalancer.LOBBY);
            }
            return;
        }

        SnkServerType serverType =
                serverBalancer == ServerBalancer.QUEUE ? ServerBalancer.LOBBY.getServerType() : serverBalancer.getServerType();

        Optional<SnkServer> selectedServer = findServer(serverType, 0);
        if (selectedServer.isEmpty()) {
            rejectPlayer(player, serverBalancer);
            return;
        }

        String serverName = selectedServer.get().getServerName();
        player.sendMessage(new TextComponent(Lang.get("proxy.connecting", "server", serverName)));
        player.connect(ProxyServer.getInstance().getServerInfo(serverName));
    }

    /**
     * Put a player directly in the queue of a game server if he enabled the auto play setting.
     *
     * @return false if the player must go to the lobby
     */
    private boolean joinGameServer(ProxiedPlayer player) {
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
        if (snkPlayer == null || !Boolean.parseBoolean(snkPlayer.getSetting(SnkPlayerSettings.AUTO_PLAY).toString())) return false;

        DIRECT_PLAYERS.asMap().remove(player);

        boolean isPremium = snkPlayer.getPower() >= RankList.PREMIUM.getPower();
        Optional<SnkServer> selectedServer = findServer(SnkServerType.MAIN, isPremium ? Server.PREMIUM_SLOTS : 0);
        if (selectedServer.isEmpty()) return false;

        Redis.publishJson(RedisTopics.LIMBO_REQUESTS,
                new LimboRequest(snkPlayer.getName(), snkPlayer.getUUID(), LimboType.QUEUE, selectedServer.get().getServerName()));
        return true;
    }

    /**
     * Find the available server with the fewest players.
     */
    private static Optional<SnkServer> findServer(SnkServerType serverType, int extraSlots) {
        return SnkAPI.get()
                .getServerManager()
                .getListServer(serverType)
                .stream()
                .filter(server -> ProxyServer.getInstance().getServerInfo(server.getServerName()) != null)
                .filter(server -> server.isOnline() && server.getPowerAccess() == 0)
                .filter(server -> server.countOnlinePlayers() < server.getMaxPlayers() + extraSlots)
                .min(new ServerComparator());
    }

    private static void rejectPlayer(ProxiedPlayer player, ServerBalancer balancer) {
        if (balancer.isRestricted()) {
            player.disconnect(NO_SERVER_FOUND);
        } else {
            player.sendMessage(NO_SERVER_FOUND);
        }
    }

    /** Sorts the servers by number of players. */
    public static class ServerComparator implements Comparator<SnkServer> {
        @Override
        public int compare(SnkServer o1, SnkServer o2) {
            return Integer.compare(o1.countOnlinePlayers(), o2.countOnlinePlayers());
        }
    }
}

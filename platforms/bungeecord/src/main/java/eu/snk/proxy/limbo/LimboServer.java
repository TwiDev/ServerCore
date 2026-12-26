/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.limbo;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.limbo.LimboRequest;
import eu.snk.api.limbo.LimboType;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.UpdatedServerStatus;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.servers.Server;
import eu.snk.proxy.CoreBungee;
import eu.snk.proxy.balancer.ServerBalancers;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.Title;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.ServerDisconnectEvent;
import net.md_5.bungee.api.event.ServerSwitchEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.scheduler.TaskScheduler;
import net.md_5.bungee.event.EventHandler;
import org.redisson.api.RList;
import org.redisson.api.RTopic;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Common proxy side: waiting server and queues of the network.
 * The queue of each server is a redis list shared by every proxy.
 */
public class LimboServer implements Listener {
    /** Address of the virtual server. Nothing listens there. */
    public static final ServerIP SERVER_IP = new ServerIP("127.0.0.1", 65535);
    /** Name of the virtual server. */
    public static final String SERVER_NAME = "limbo-1";

    /** Server selected by each waiting player. */
    public static final Map<ProxiedPlayer, LimboServerSelected> selectedServer = new ConcurrentHashMap<>();

    /** Number of players sent to each server every {@link #BUCKET_PERIOD} seconds. */
    private static final int BUCKET_SIZE = 3;
    private static final int BUCKET_PERIOD = 5;

    /** Players of this proxy who can join each server, sent little by little. */
    private static final Map<String, List<ProxiedPlayer>> bucketsConnection = new ConcurrentHashMap<>();

    private static final Logger logger = Logger.getLogger("LimboServer");

    private static final ServerInfo serverInfo = ProxyServer.getInstance().constructServerInfo(
            SERVER_NAME, new InetSocketAddress(SERVER_IP.getIp(), SERVER_IP.getPort()), "", false);

    /** Number of dots of the waiting animation. */
    private final AtomicInteger dot = new AtomicInteger(0);

    /** Create the virtual server and start the queues. */
    public void initServer() {
        logger.info("Init limbo server ...");
        ProxyServer.getInstance().getServers().put(SERVER_NAME, serverInfo);
        logger.info("Register limbo server successfully!");

        this.constructListeners();

        TaskScheduler scheduler = ProxyServer.getInstance().getScheduler();
        scheduler.schedule(CoreBungee.getInstance(), this::sendBuckets, 0, BUCKET_PERIOD, TimeUnit.SECONDS);
        scheduler.schedule(CoreBungee.getInstance(), this::updateTitles, 0, 1, TimeUnit.SECONDS);
    }

    /**
     * Send the next players of each bucket to their server.
     */
    private void sendBuckets() {
        bucketsConnection.forEach((serverName, waitingPlayers) -> {
            List<ProxiedPlayer> players = waitingPlayers.stream().limit(BUCKET_SIZE).collect(Collectors.toList());
            if (players.isEmpty()) return;

            waitingPlayers.removeAll(players);

            ServerInfo server = ProxyServer.getInstance().getServerInfo(serverName);
            SnkServer snkServer = SnkAPI.get().getServerManager().getServer(serverName);
            if (server == null || snkServer == null) return;

            for (ProxiedPlayer player : players) {
                if (!player.isConnected()) continue;

                boolean premium = isPremium(SnkPlayer.getPlayer(player.getName()));
                if (snkServer.countOnlinePlayers() < getSlots(snkServer.getMaxPlayers(), premium)) {
                    player.connect(server);
                } else {
                    logger.info("Cancel bucket connection: too many players on " + serverName + (premium ? " (Premium)" : ""));
                }
            }
        });
    }

    /**
     * Animate the title shown to the waiting players.
     */
    private void updateTitles() {
        if (dot.get() > 3) dot.set(0);

        for (ProxiedPlayer player : serverInfo.getPlayers()) {
            LimboServerSelected selected = selectedServer.get(player);
            if (selected == null || !player.isConnected()) continue;

            player.sendTitle(createTitle(createQueueTitle(selected.getServerName())));

            if (selected.isPremium()) {
                player.sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(Lang.get("queue.priority")));
            }
        }

        dot.incrementAndGet();
    }

    private static boolean isPremium(SnkPlayer snkPlayer) {
        return snkPlayer != null && snkPlayer.getPower() >= RankList.PREMIUM.getPower();
    }

    private static int getSlots(int maxPlayers, boolean premium) {
        return premium ? maxPlayers + Server.PREMIUM_SLOTS : maxPlayers;
    }

    private static boolean isLobby(String serverName) {
        return serverName.equals(ServerBalancers.LOBBY_BALANCER);
    }

    private TextComponent createQueueTitle(String serverName) {
        String dots = ".".repeat(dot.get());

        TextComponent title = new TextComponent(isLobby(serverName) ? Lang.get("queue.title", "dots", dots)
                                                                    : Lang.get("queue.title-server", "server", serverName, "dots", dots));
        title.setColor(isLobby(serverName) ? ChatColor.GREEN : ChatColor.AQUA);

        return title;
    }

    /**
     * Create a title which stays until the player leaves the limbo.
     */
    private static Title createTitle(TextComponent title) {
        return ProxyServer.getInstance().createTitle().title(title).fadeIn(0).fadeOut(0).stay(Integer.MAX_VALUE);
    }

    /**
     * Update the queues when a player leaves a server.
     *
     * @param event disconnection from a server
     */
    @EventHandler
    public void disconnect(ServerDisconnectEvent event) {
        this.updateQueue(event.getTarget().getName().equals(SERVER_NAME) ? event.getPlayer() : null);
    }

    /**
     * Update the queues when a player changes of server.
     *
     * @param event change of server
     */
    @EventHandler
    public void switchServer(ServerSwitchEvent event) {
        boolean fromLimbo = event.getFrom() != null && event.getFrom().getName().equals(SERVER_NAME);
        this.updateQueue(fromLimbo ? event.getPlayer() : null);
    }

    /**
     * Remove the player from the queues when he leaves the network.
     *
     * @param event disconnection from the network
     */
    @EventHandler
    public void onLeave(PlayerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();
        if (player.getServer() == null || player.getServer().getInfo() == null) return;

        this.updateQueue(player.getServer().getInfo().getName().equals(SERVER_NAME) ? player : null);
    }

    /**
     * Update every queue.
     *
     * @param switchedPlayer player to remove from the queues, or null
     */
    public void updateQueue(ProxiedPlayer switchedPlayer) {
        for (SnkServer snkServer : SnkAPI.get().getServerManager().getListServer()) {
            ServerInfo server = ProxyServer.getInstance().getServerInfo(snkServer.getServerName());
            if (server == null) continue;

            RList<String> queue = getQueue(server.getName());
            if (!queue.isExists()) continue;

            if (switchedPlayer != null) {
                queue.remove(switchedPlayer.getName());
                selectedServer.remove(switchedPlayer);
            }

            this.updateQueue(snkServer, server, new ArrayList<>(queue));
        }
    }

    private void updateQueue(SnkServer snkServer, ServerInfo server, List<String> queue) {
        List<ProxiedPlayer> bucket = bucketsConnection.computeIfAbsent(server.getName(), name -> new CopyOnWriteArrayList<>());
        // Only the players of this proxy can be updated
        List<ProxiedPlayer> playersInQueue =
                serverInfo.getPlayers().stream().filter(player -> queue.contains(player.getName())).collect(Collectors.toList());

        boolean isClosed = snkServer.isInMaintenance() || snkServer.getPowerAccess() > 0;
        int maxPlayers = snkServer.getMaxPlayers();

        for (String playerName : queue) {
            ProxiedPlayer player = ProxyServer.getInstance().getPlayer(playerName);
            if (player == null || !playersInQueue.contains(player)) continue;

            TextComponent position = new TextComponent(
                    Lang.get("queue.position", "position", queue.indexOf(playerName) + 1, "total", playersInQueue.size()));

            if (isClosed) {
                selectedServer.remove(player);
                sendMaintenance(player, server.getName(), position);
                continue;
            }

            boolean premium = isPremium(SnkPlayer.getPlayer(playerName));
            selectedServer.putIfAbsent(player, new LimboServerSelected(server.getName(), premium));

            player.sendTitle(createTitle(createQueueTitle(server.getName())).subTitle(position));

            if (!bucket.contains(player) && server.getPlayers().size() + bucket.size() < getSlots(maxPlayers, premium)) {
                bucket.add(player);
            }
        }
    }

    private static void sendMaintenance(ProxiedPlayer player, String serverName, TextComponent position) {
        String name = isLobby(serverName) ? Lang.get("queue.network-name") : serverName;
        player.sendTitle(createTitle(new TextComponent(Lang.get("queue.maintenance-title", "server", name))).subTitle(position));

        player.sendMessage(" ");
        player.sendMessage(new TextComponent(Lang.get("queue.maintenance")));
        player.sendMessage(" ");
    }

    private static RList<String> getQueue(String serverName) {
        return Redis.client().getList("queue:" + serverName);
    }

    private void constructListeners() {
        RTopic requestsTopic = Redis.client().getTopic(RedisTopics.LIMBO_REQUESTS);
        if (requestsTopic.countListeners() > 0) {
            logger.info("Too many listeners on the limbo requests topic, can't listen!");
            return;
        }

        Redis.subscribe(Redis.client(), Server.SERVER_STATE_CHANGE_TOPIC, serverName -> this.updateQueue(null));
        Redis.subscribeJson(Redis.client(), Server.SERVER_TOPIC, UpdatedServerStatus.class, this::onServerStatus);
        Redis.subscribeJson(Redis.client(), RedisTopics.LIMBO_REQUESTS, LimboRequest.class, this::onLimboRequest);
    }

    private void onServerStatus(UpdatedServerStatus status) {
        if (status.getServerName() == null) return;

        RList<String> queue = getQueue(status.getServerName());
        if (!queue.isExists()) return;

        if (status.getStatusType() == UpdatedServerStatus.StatusType.REGISTER) {
            this.updateQueue(null);
        } else if (status.getStatusType() == UpdatedServerStatus.StatusType.DESTROY) {
            String message = Lang.get("queue.server-offline", "server", status.getServerName());

            serverInfo.getPlayers().stream().filter(player -> queue.contains(player.getName())).forEach(player -> {
                player.sendMessage(message);
                player.sendTitle(ProxyServer.getInstance()
                                .createTitle()
                                .subTitle(new TextComponent(message))
                                .fadeIn(0)
                                .stay(Integer.MAX_VALUE)
                                .fadeOut(0));
            });
        }
    }

    private void onLimboRequest(LimboRequest request) {
        ProxiedPlayer proxiedPlayer = ProxyServer.getInstance().getPlayer(request.getName());
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(request.getName());
        if (proxiedPlayer == null || !proxiedPlayer.isConnected() || snkPlayer == null) return;

        if (request.getLimboType() != LimboType.QUEUE) {
            proxiedPlayer.connect(serverInfo);
            return;
        }

        String serverName = request.getFallbackServer();
        if (!SnkAPI.get().getServerManager().isServerExist(serverName)) {
            proxiedPlayer.sendMessage(Lang.get("queue.unknown-server"));
            return;
        }

        proxiedPlayer.connect(serverInfo);

        boolean premium = isPremium(snkPlayer);
        this.joinQueue(getQueue(serverName), request.getName(), premium);

        if (isLobby(serverName)) {
            proxiedPlayer.sendMessage(Lang.get("queue.joined-network"));
        } else {
            proxiedPlayer.sendMessage(Lang.get("queue.joined", "server", serverName));
            proxiedPlayer.sendMessage(Lang.get("queue.lobby-hint"));
        }

        selectedServer.put(proxiedPlayer, new LimboServerSelected(serverName, premium));
        this.updateQueue(null);
    }

    /**
     * Premium players are placed behind the other premium players, but before everyone else.
     */
    private void joinQueue(RList<String> queue, String playerName, boolean premium) {
        if (queue.contains(playerName)) return;

        if (premium) {
            int index = Math.toIntExact(queue.stream().filter(name -> isPremium(SnkPlayer.getPlayer(name))).count());
            queue.add(index, playerName);
        } else {
            queue.add(playerName);
        }
    }
}

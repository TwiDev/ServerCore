/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.servers;

import eu.snk.common.redis.keys.ServerRedis;
import eu.snk.common.database.model.ServerTemplate;
import eu.snk.common.database.Database;
import eu.snk.api.SnkAPI;
import eu.snk.api.manager.redisson.template.RedissonTemplate;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerPlayer;
import eu.snk.api.servers.SnkServerStatus;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.UpdatedServerStatus;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.redis.Redis;
import lombok.Getter;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;

import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/** Running server, whose state is in Redis. */
public class Server implements SnkServer {
    private static final Logger LOGGER = Logger.getLogger(Server.class.getSimpleName());

    /** Slots added to the server limit for the premium players. */
    public static final int PREMIUM_SLOTS = 15;

    private static final int DEFAULT_LIMIT = 100;

    /** Redis channel: a server starts, stops, or must be created or stopped. The messages are {@link UpdatedServerStatus}. */
    public static final String SERVER_TOPIC = "snkServersStatus";

    /** Redis channel: a player joins or leaves a server. The messages are {@link SnkServerPlayer}. */
    public static final String SERVER_PLAYERS_TOPIC = "snkServersPlayers";

    /** Redis channel: the limit, the access or the maintenance of a server changes. The messages are the names of the servers. */
    public static final String SERVER_STATE_CHANGE_TOPIC = "snkServersStateChange";

    /** Name of the server. */
    @Getter private final String name;

    /** State of the server in Redis. */
    @Getter private RedissonTemplate<ServerRedis> redis;

    private long serverId;

    private int serverLimit = DEFAULT_LIMIT;

    private SnkServerType serverType = SnkServerType.UNKNOWN;

    /**
     * Use a server which is already registered.
     *
     * @param id identifier of the server
     */
    public Server(long id) {
        this.serverId = id;

        this.redis = Redis.template(ServerRedis.class, id).setupCache(ServerTemplate.class);
        this.name = redis.getString(ServerRedis.SERVER_NAME);

        if (name == null) {
            throw new NullPointerException("Server is not loaded in redis");
        }
    }

    /**
     * Register a server with the default number of players.
     *
     * @param name name of the server
     * @param server address of the server
     * @param type kind of server
     */
    public Server(String name, ServerIP server, SnkServerType type) {
        this(name, server, type, DEFAULT_LIMIT);
    }

    /**
     * Register a server.
     *
     * @param name name of the server
     * @param server address of the server
     * @param type kind of server
     * @param limit maximum number of players
     */
    public Server(String name, ServerIP server, SnkServerType type, int limit) {
        this.name = name;
        this.serverType = type;
        this.serverLimit = limit;

        this.initServer(server);
    }

    @Override
    public void initServer(ServerIP serverIP) {
        if (name == null) return;

        ServerTemplate server = Database.servers().findOrCreate(name, serverType, serverLimit, serverIP);

        this.serverId = ((Number) server.getPrimaryValue()).longValue();
        this.redis = Redis.template(ServerRedis.class, serverId).setupModel(server);

        Redis.client().getMap(ServerManager.REDIS_MAP_KEY).put(name, String.valueOf(serverId));
        this.publishStatus(UpdatedServerStatus.StatusType.REGISTER);
    }

    private void publishStatus(UpdatedServerStatus.StatusType statusType) {
        Redis.publishJson(SERVER_TOPIC, new UpdatedServerStatus(name, serverId, statusType));
    }

    /**
     * Tell the network that the limit, the access or the maintenance of this server has changed.
     */
    private void publishStateChange() {
        Redis.publish(SERVER_STATE_CHANGE_TOPIC, name);
    }

    /**
     * Uuids of the players connected to this server.
     */
    private RList<String> players(RedissonClient client) {
        return client.getList(redis.getPath() + ServerRedis.SERVER_PLAYERS.toString().toLowerCase());
    }

    @Override
    public int getMaxPlayers() {
        return Math.toIntExact(redis.getLong(ServerRedis.SERVER_LIMIT));
    }

    @Override
    public void setMaxPlayers(int i) {
        redis.setLong(ServerRedis.SERVER_LIMIT, i);

        this.publishStateChange();
    }

    @Override
    public void changeMaintenance(boolean b) {
        redis.setString(ServerRedis.SERVER_STATUS, (b ? SnkServerStatus.MAINTENANCE : SnkServerStatus.ONLINE).toString());

        this.publishStateChange();
    }

    @Override
    public String getServerName() {
        return name;
    }

    @Override
    public Collection<SnkPlayer> getPlayerList() {
        return getPlayerUUIDList()
                .stream()
                .map(uuid -> SnkAPI.get().getPlayerManager().getPlayer(UUID.fromString(uuid)))
                // The player may have left in the meantime
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public Collection<String> getPlayerUUIDList() {
        return players(Redis.reader());
    }

    @Override
    public int countOnlinePlayers() {
        return players(Redis.reader()).size();
    }

    @Override
    public int countPoweredPlayers() {
        return SnkServer.super.countPoweredPlayers();
    }

    @Override
    public int countPoweredPlayers(int i) {
        return Math.toIntExact(getPlayerList().stream().filter(player -> player.getRank().getPower() >= i).count());
    }

    @Override
    public long getLastPing() {
        return 0;
    }

    @Override
    public Object getServerResponseMessage(int i) {
        return null;
    }

    @Override
    public boolean isInMaintenance() {
        return getServerStatus() == SnkServerStatus.MAINTENANCE;
    }

    @Override
    public boolean isOnline() {
        return getServerStatus() == SnkServerStatus.ONLINE;
    }

    @Override
    public ServerIP getServerIP() {
        return new ServerIP(redis.getString(ServerRedis.SERVER_ADDRESS), Math.toIntExact(redis.getLong(ServerRedis.SERVER_PORT)));
    }

    @Override
    public int getPowerAccess() {
        return Math.toIntExact(redis.getLong(ServerRedis.SERVER_ACCESS));
    }

    @Override
    public void setPowerAccess(int value) {
        redis.setLong(ServerRedis.SERVER_ACCESS, value);

        this.publishStateChange();
    }

    @Override
    public void shutdown() {
        LOGGER.info("Delete server " + getServerName());

        Redis.client().getMap(ServerManager.REDIS_MAP_KEY).remove(this.getServerName());
        redis.removeCache();
        Database.servers().delete(serverId);

        this.publishStatus(UpdatedServerStatus.StatusType.DESTROY);
    }

    @Override
    public SnkServerStatus getServerStatus() {
        return SnkServerStatus.valueOf(redis.getString(ServerRedis.SERVER_STATUS));
    }

    @Override
    public SnkServerType getServerType() {
        return SnkServerType.valueOf(redis.getString(ServerRedis.SERVER_TYPE));
    }

    @Override
    public long getServerId() {
        return serverId;
    }

    @Override
    public void setPlayerInServer(SnkPlayer snkPlayer) {
        RList<String> players = players(Redis.client());
        UUID uuid = snkPlayer.getUUID();

        players.add(uuid.toString());

        Redis.publishJson(SERVER_PLAYERS_TOPIC,
                new SnkServerPlayer(SnkServerPlayer.PlayerUpdateType.ADD, name, serverId, snkPlayer.getName(), uuid, players.size()));
    }

    @Override
    public void removePlayerInServer(UUID uuid) {
        RList<String> players = players(Redis.client());
        players.remove(uuid.toString());

        Redis.publishJson(SERVER_PLAYERS_TOPIC,
                new SnkServerPlayer(SnkServerPlayer.PlayerUpdateType.REMOVE, name, serverId, null, uuid, players.size()));
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.servers;

import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerManager;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.redis.Redis;
import lombok.Getter;
import org.redisson.api.RedissonClient;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Finds the running servers, listed in Redis. */
@Getter
public class ServerManager implements SnkServerManager {
    /** Redis map of the running servers: name and identifier. */
    public static final String REDIS_MAP_KEY = "servers/map";

    /** Connection used to read in Redis. */
    private final RedissonClient redissonClient;

    /** Create the manager. The connection to Redis must be opened. */
    public ServerManager() {
        this.redissonClient = Redis.reader();
    }

    @Override
    public List<SnkServer> getListServer() {
        List<SnkServer> serverList = new ArrayList<>();

        RedissonClient redis = Redis.reader();
        for (Object serverName : redis.getMap(REDIS_MAP_KEY).keySet()) {
            SnkServer server = getServer((String) serverName);
            // The server may have been removed in the meantime
            if (server != null) serverList.add(server);
        }

        return serverList;
    }

    @Override
    public List<SnkServer> getListServer(SnkServerType snkServerType) {
        return this.getListServer().stream().filter(server -> server.getServerType() == snkServerType).collect(Collectors.toList());
    }

    @Override
    public boolean isServerExist(String s) {
        if (s == null) return false;
        return Redis.reader().getMap(REDIS_MAP_KEY).containsKey(s);
    }

    @Override
    public SnkServer getServer(String s) {
        if (!isServerExist(s)) return null;

        return this.getServer(Long.parseLong(redissonClient.getMap(REDIS_MAP_KEY).get(s).toString()));
    }

    /**
     * Find a server.
     *
     * @param id identifier of the server
     * @return the server, or null if it is not registered
     */
    public SnkServer getServer(long id) {
        try {
            return new Server(id);
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Register a server with the default number of players.
     *
     * @param name name of the server
     * @param serverIP address of the server
     * @param type kind of server
     * @return the registered server, or null if the name or the address is missing
     */
    @Deprecated
    public SnkServer initServer(String name, ServerIP serverIP, SnkServerType type) {
        if (name == null || serverIP == null) return null;
        if (!isServerExist(name)) return new Server(name, serverIP, type);
        return getServer(name);
    }

    @Override
    public SnkServer initServer(String name, ServerIP serverIP, SnkServerType type, int i) {
        if (name == null || serverIP == null) return null;
        if (!isServerExist(name)) return new Server(name, serverIP, type, i);
        return getServer(name);
    }
}

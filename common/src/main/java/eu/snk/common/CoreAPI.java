/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common;

import eu.snk.api.leaderboard.LeaderboardManager;
import eu.snk.api.SnkAPI;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.environment.Environment;
import eu.snk.api.moderators.ModeratorManager;
import eu.snk.api.relationships.IRelationshipManager;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.squad.SquadManager;
import eu.snk.common.moderator.NetworkModeratorManager;
import eu.snk.common.players.PlayerManager;
import eu.snk.common.relationships.RelationshipManager;
import eu.snk.common.servers.ServerManager;
import eu.snk.common.squad.SnkSquadManager;
import eu.snk.common.utils.NetworkConfig;
import lombok.Getter;

import java.io.File;

/**
 * Implementation of the API, shared by the proxies and the game servers.
 *
 * <p>It opens the connections to MySQL and Redis, creates the managers, then registers the server on the network. Each platform creates
 * one object of this class when its plugin starts.
 */
public class CoreAPI extends SnkAPI {
    /** Folder of the database credentials, outside of the server files. */
    public static final String DATA_FOLDER = NetworkConfig.DATA_FOLDER;

    /** Name of this module. */
    @Getter public static final String NAME = "SNK-COMMON";

    /** Commit used to compile the project. The value is replaced by Maven. */
    @Getter public static final String GIT_VERSION = "DEV"; // A fallback for running in IDEs

    /** Version of the project. The value is replaced by Maven. */
    @Getter public static final String VERSION = "DEV"; // A fallback for running in IDEs

    /** Plugin which runs the API. */
    @Getter private final CorePlugin plugin;

    private Drivers<SQLConnection> sqlDriver;

    /** Main connection to Redis, used to write. */
    @Getter private Drivers<RedissonConnection> redissonDriver;

    /** Connection to the local copy of Redis, or null if there is none. */
    @Getter private Drivers<RedissonConnection> redissonReplicaDriver;

    /** Connection used to read in Redis. */
    @Getter private Drivers<RedissonConnection> redissonGetterDriver;

    /** Finds the servers of the network. */
    @Getter private ServerManager serverManager;

    private NetworkModeratorManager moderatorManager;

    private RelationshipManager relationshipManager;

    /** If the data of the players is saved when they leave this server. */
    @Getter private boolean playerDisconnection;

    private PlayerManager playerManager;

    private SnkSquadManager squadManager;

    /**
     * Start the API.
     *
     * @param plugin plugin which runs the API
     */
    public CoreAPI(CorePlugin plugin) {
        super(plugin.getPlugin());

        this.setPlatform(plugin.getPlatformType());
        this.plugin = plugin;

        this.initApi();
        this.initManagers();

        // Init server model
        plugin.initServer();
    }

    @Override
    public void initApi() {
        this.sqlDriver = new Drivers<>(new Environment(DriverType.MYSQL, DATA_FOLDER + "sql.properties"));
        this.redissonDriver = new Drivers<>(new Environment(DriverType.REDISSON, DATA_FOLDER + "redis.properties"));

        // Data is read from the replica when there is one on this node
        File replica = new File(DATA_FOLDER + "redis_replica.properties");
        if (replica.exists()) {
            this.redissonReplicaDriver = new Drivers<>(new Environment(DriverType.REDISSON, replica.getPath()));
            this.redissonGetterDriver = redissonReplicaDriver;
        } else {
            this.redissonReplicaDriver = null;
            this.redissonGetterDriver = redissonDriver;
        }
    }

    /** Create the managers. The connections must be opened. */
    public void initManagers() {
        this.serverManager = new ServerManager();
        this.playerManager = new PlayerManager();
        this.squadManager = new SnkSquadManager();
        this.moderatorManager = new NetworkModeratorManager();
        this.relationshipManager = new RelationshipManager();
    }

    @Override
    public IRelationshipManager getRelationshipManager() {
        return relationshipManager;
    }

    @Override
    public String getServerName() {
        return plugin.getServerName();
    }

    @Override
    public Drivers<SQLConnection> getSQLDriver() {
        return sqlDriver;
    }

    @Override
    public void setPlayerDisconnection(boolean b) {
        this.playerDisconnection = b;
    }

    @Override
    public boolean isPlayerDisconnectionDetection() {
        return playerDisconnection;
    }

    @Override
    public boolean isBungee() {
        return getServer().getServerType() == SnkServerType.PRIVATE;
    }

    @Override
    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    @Override
    public SquadManager getSquadManager() {
        return squadManager;
    }

    @Override
    public ModeratorManager getModeratorManager() {
        return moderatorManager;
    }

    /**
     * The API declares the leaderboards, but this project does not implement them yet.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public LeaderboardManager getLeaderboardManager() {
        throw new UnsupportedOperationException("The leaderboards are not implemented");
    }

    @Override
    public SnkServer getServer() {
        return getServerManager().getServer(this.getServerName());
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api;

import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.leaderboard.LeaderboardManager;
import eu.snk.api.moderators.ModeratorManager;
import eu.snk.api.platform.PlatformType;
import eu.snk.api.players.SnkPlayerManager;
import eu.snk.api.relationships.IRelationshipManager;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerManager;
import eu.snk.api.squad.SquadManager;
import eu.snk.api.utils.NetworkBoost;
import eu.snk.tools.properties.utils.PropertiesGit;

/**
 * Entry point of the API.
 *
 * <p>The plugin of SNK Core creates one object of this class when it starts. The other plugins get it with {@link #get()} and use its
 * managers:
 *
 * <pre>{@code
 * SnkPlayer player = SnkAPI.get().getPlayerManager().getPlayer("TwiDev");
 * player.sendMessage("Hello!");
 * }</pre>
 *
 * <p>The network is made of several proxies and game servers. They share their live data in Redis and save the durable data in MySQL.
 */
public abstract class SnkAPI {
    private static SnkAPI instance;

    private final PropertiesGit properties;
    private final Object plugin;

    private PlatformType platform;

    private NetworkBoost networkBoost;

    /**
     * Prepare the API. The subclass opens the connections and creates the managers.
     *
     * @param plugin plugin which starts the API
     */
    public SnkAPI(Object plugin) {
        instance = this;
        this.plugin = plugin;

        this.properties = new PropertiesGit();
    }

    /** {@return the booster currently active on this server, or null} */
    public NetworkBoost getNetworkBoost() {
        return networkBoost;
    }

    /**
     * Change the booster active on this server.
     *
     * @param networkBoost new booster, or null
     */
    public void setNetworkBoost(NetworkBoost networkBoost) {
        this.networkBoost = networkBoost;
    }

    /**
     * Open the connections to the databases and create the managers. It must be called once, when the plugin starts.
     */
    public abstract void initApi();

    /**
     * Get the server name (for example Main_435fvb345).
     *
     * @return server's name
     */
    public abstract String getServerName();

    /**
     * Get the root plugin of the API.
     *
     * @return root plugin instance
     */
    public Object getPlugin() {
        return this.plugin;
    }

    /**
     * Get the platform of the plugin.
     *
     * @return platform Type
     */
    public PlatformType getPlatform() {
        return this.platform;
    }

    /** {@return the manager which finds the players} */
    public abstract SnkPlayerManager getPlayerManager();

    /** {@return the manager which finds the squads} */
    public abstract SquadManager getSquadManager();

    /** {@return the manager which finds the servers of the network} */
    public abstract SnkServerManager getServerManager();

    /** {@return the manager which finds the moderators} */
    public abstract ModeratorManager getModeratorManager();

    /** {@return the manager which ranks the players} */
    public abstract LeaderboardManager getLeaderboardManager();

    /** {@return the server where this code is running} */
    public abstract SnkServer getServer();

    /** {@return the manager of the friends} */
    public abstract IRelationshipManager getRelationshipManager();

    /** {@return the connection to the MySQL database} */
    public abstract Drivers<SQLConnection> getSQLDriver();

    /** {@return the main connection to Redis, used to write} */
    public abstract Drivers<RedissonConnection> getRedissonDriver();

    /** {@return the connection to the local copy of Redis, or null if there is none} */
    public abstract Drivers<RedissonConnection> getRedissonReplicaDriver();

    /** {@return the connection used to read in Redis: the local copy if there is one, the main server otherwise} */
    public abstract Drivers<RedissonConnection> getRedissonGetterDriver();

    /**
     * Choose if the data of the players is saved when they leave this server.
     *
     * @param clearCache true to save the data
     */
    public abstract void setPlayerDisconnection(boolean clearCache);

    /** {@return if the data of the players is saved when they leave this server} */
    public abstract boolean isPlayerDisconnectionDetection();

    /**
     * Change the platform type.
     *
     * @param type platform Type
     */
    public void setPlatform(PlatformType type) {
        this.platform = type;
    }

    /**
     * Version of the code. The API does not fill it: a plugin can read its own version with {@link eu.snk.tools.properties.PropertiesLib}.
     *
     * @return the version, whose values are empty
     */
    public PropertiesGit getProperties() {
        return properties;
    }

    /** {@return if this code is running on a proxy} */
    public abstract boolean isBungee();

    /**
     * Get the instance of the API.
     *
     * @return instance
     */
    public static SnkAPI get() {
        return instance;
    }
}

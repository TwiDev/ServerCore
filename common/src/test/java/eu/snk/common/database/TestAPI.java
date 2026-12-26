/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database;

import eu.snk.api.SnkAPI;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.leaderboard.LeaderboardManager;
import eu.snk.api.moderators.ModeratorManager;
import eu.snk.api.players.SnkPlayerManager;
import eu.snk.api.relationships.IRelationshipManager;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerManager;
import eu.snk.api.squad.SquadManager;

/**
 * API which only gives access to the database.
 */
class TestAPI extends SnkAPI {
    private final Drivers<SQLConnection> database;

    TestAPI(Drivers<SQLConnection> database) {
        super(null);
        this.database = database;
    }

    @Override
    public Drivers<SQLConnection> getSQLDriver() {
        return database;
    }

    @Override
    public void initApi() {}

    @Override
    public String getServerName() {
        return "test";
    }

    @Override
    public SnkPlayerManager getPlayerManager() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SquadManager getSquadManager() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SnkServerManager getServerManager() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ModeratorManager getModeratorManager() {
        throw new UnsupportedOperationException();
    }

    @Override
    public LeaderboardManager getLeaderboardManager() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SnkServer getServer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public IRelationshipManager getRelationshipManager() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Drivers<RedissonConnection> getRedissonDriver() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Drivers<RedissonConnection> getRedissonReplicaDriver() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Drivers<RedissonConnection> getRedissonGetterDriver() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerDisconnection(boolean clearCache) {}

    @Override
    public boolean isPlayerDisconnectionDetection() {
        return false;
    }

    @Override
    public boolean isBungee() {
        return false;
    }
}

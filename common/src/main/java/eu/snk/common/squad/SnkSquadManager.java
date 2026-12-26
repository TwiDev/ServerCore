/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.squad;

import eu.snk.common.database.Database;
import eu.snk.api.SnkAPI;
import eu.snk.api.squad.Squad;
import eu.snk.api.squad.SquadComparator;
import eu.snk.api.squad.SquadInfo;
import eu.snk.api.squad.SquadManager;
import eu.snk.common.redis.Redis;
import org.redisson.api.RedissonClient;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Finds the squads: in Redis if they are loaded, in the database otherwise. */
public class SnkSquadManager implements SquadManager {
    /** Redis map of the loaded squads: name and identifier. */
    public static final String REDIS_KEY = "squads/map";

    private static List<Squad> cachedRandomSquad = new ArrayList<>();

    @Override
    public Squad getSquadByPlayer(String playerName) {
        String squadName = SnkAPI.get().getPlayerManager().getPlayer(playerName).getScad();

        return squadName.equals("none") ? null : getSquad(squadName);
    }

    @Override
    public boolean hasSquad(String s) {
        return getSquadByPlayer(s) != null;
    }

    @Override
    public Squad getSquad(String s) {
        if (exists(s)) {
            return new SnkSquad(Long.parseLong(getRedisson().getMap(REDIS_KEY).get(s).toString()));
        } else {
            return new SnkSquad(s);
        }
    }

    @Override
    public Squad getSquad(long l) {
        return new SnkSquad(l);
    }

    @Override
    public Squad getSquadByAuthor(String s) {
        return null;
    }

    @Override
    public boolean exists(String s) {
        return getRedisson().getMap(REDIS_KEY).containsKey(s);
    }

    @Override
    public boolean exists(long l) {
        return getRedisson().getMap(REDIS_KEY).containsValue(String.valueOf(l));
    }

    @Override
    public void createScad(String s, UUID uuid) {
        new SnkSquad(s, uuid);
    }

    @Override
    public CompletableFuture<List<SquadInfo>> getAsyncSquads(int min, int max, SquadComparator squadComparator) {
        return Database.squads().findPage(min, max - min, squadComparator);
    }

    @Override
    public boolean isCreated(String name) {
        return Database.squads().exists(name);
    }

    /** {@return the connection used to read in Redis} */
    public RedissonClient getRedisson() {
        return Redis.reader();
    }

    /** {@return the last random list of squads} */
    public static List<Squad> getCachedRandomSquad() {
        return cachedRandomSquad;
    }

    /**
     * Remember a random list of squads.
     *
     * @param cachedRandomSquad squads to remember
     */
    public static void setCachedRandomSquad(List<Squad> cachedRandomSquad) {
        SnkSquadManager.cachedRandomSquad = cachedRandomSquad;
    }
}

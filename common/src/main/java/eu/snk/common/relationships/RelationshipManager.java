/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.relationships;

import eu.snk.api.Callback;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.relationship.Relationship;
import eu.snk.api.relationships.IRelationshipManager;
import eu.snk.api.relationships.IRelationshipModel;
import eu.snk.common.redis.Redis;
import lombok.Getter;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Waiting time between two friend requests.
 *
 * <p>The relationships themselves are in the database, see {@link eu.snk.common.database.repository.RelationshipRepository}.
 */
public class RelationshipManager implements IRelationshipManager {
    /** Only object of this class. */
    @Getter private static RelationshipManager instance;

    private final RedissonClient redissonClient;

    private final RMapCache<Integer, String> requests;

    /** Create the manager. The connection to Redis must be opened. */
    public RelationshipManager() {
        this.redissonClient = Redis.client();

        this.requests = redissonClient.getMapCache("relationships/requests");

        instance = this;
    }

    /**
     * Remember a request, so it cannot be sent again before some time.
     *
     * @param id identifier of the relationship
     * @param target player who receives the request
     * @param time time to wait, in seconds
     */
    public void setCooldown(int id, SnkOfflinePlayer target, int time) {
        requests.put(id, target.getName(), time, TimeUnit.SECONDS);
    }

    /**
     * Forget a request.
     *
     * @param id identifier of the relationship
     */
    public void remove(int id) {
        requests.remove(id);
    }

    /** {@return the name of the player who receives each recent request, by identifier. The entries disappear with time} */
    public RMapCache<Integer, String> getRequests() {
        return requests;
    }

    @Override
    public void getRelationship(UUID uuid, Callback<List<IRelationshipModel>> callback, int i, int i1) {}

    @Override
    public IRelationshipModel getRelationship(UUID uuid, UUID uuid1) {
        return null;
    }

    @Override
    public IRelationshipModel getRelationship(int i) {
        return null;
    }

    @Override
    public IRelationshipModel createRelationShip(Relationship relationship) {
        return null;
    }
}

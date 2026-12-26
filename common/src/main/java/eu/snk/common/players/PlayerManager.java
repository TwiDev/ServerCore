/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players;

import eu.snk.common.database.Database;
import ch.twidev.swiftlogin.api.SwiftLogin;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.SnkPlayerManager;
import eu.snk.common.redis.Redis;
import lombok.Getter;
import org.redisson.api.RedissonClient;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Finds the players, connected or not. */
@Getter
public class PlayerManager implements SnkPlayerManager {
    /** Redis map of the connected players: name and unique id. */
    public static final String PLAYERS_MAP = "players/map";

    /** Connection used to read in Redis. */
    private final RedissonClient redissonClient;

    private static final Cache<UUID, Integer> queuedDisconnectPlayers =
            CacheBuilder.newBuilder().expireAfterAccess(30, TimeUnit.SECONDS).expireAfterWrite(30, TimeUnit.SECONDS).build();

    /** Create the manager. The connection to Redis must be opened. */
    public PlayerManager() {
        this.redissonClient = Redis.reader();
    }

    /**
     * Get the SnkPlayer with this name / nick (supported but take more query on redis, please use SnkPlayerManager.getPlayer(memberID) if you can).
     * @param name this need to be the name of the player / nick
     * @return SnkPlayer or null if the player is not loaded
     */

    @Override
    public SnkPlayer getPlayer(String name) {
        if (isLoadedPlayer(name)) return new NetworkPlayer(UUID.fromString(redissonClient.getMap(PLAYERS_MAP).get(name).toString()));

        return null;
    }

    /**
     * Get the SnkPlayer with this UUID (supported but take more query on redis, please use SnkPlayerManager.getPlayer(memberID) if you can).
     * @param uuid this need to be the UUID of the Player
     * @return SnkPlayerModerator or null if player is not loaded or not a moderator
     */

    @Override
    public SnkPlayer getPlayer(UUID uuid) {
        if (!isLoadedPlayer(uuid)) {
            return null;
        }

        return new NetworkPlayer(uuid);
    }

    @Override
    public SnkPlayer getPlayer(long l) {
        return null;
    }

    @Override
    public SnkOfflinePlayer getOfflinePlayer(String name) {
        SnkPlayer snkPlayer = getPlayer(name);
        if (snkPlayer != null) return snkPlayer;

        return new NetworkOfflinePlayer(name, true);
    }

    @Override
    @Deprecated
    public SnkOfflinePlayer getOfflinePlayer(UUID uuid) {
        SnkPlayer snkPlayer = getPlayer(uuid);
        if (snkPlayer != null) return snkPlayer;

        return new NetworkOfflinePlayer(uuid, true);
    }

    @Override
    public SnkOfflinePlayer getPlayerByProfile(UUID profileId) {
        return Database.players()
                .findByProfile(profileId)
                .<SnkOfflinePlayer>map(player -> {
                    SnkPlayer connected = getPlayer(UUID.fromString(player.getUuid().getValue()));

                    return connected != null ? connected : new NetworkOfflinePlayer(player, true);
                })
                .orElse(null);
    }

    @Override
    public SnkPlayer initPlayer(SwiftLogin<?> swiftLogin, String s, UUID uuid) {
        if (isLoadedPlayer(uuid)) return getPlayer(uuid);
        return new NetworkPlayer(swiftLogin, s);
    }

    @Override
    public boolean isLoadedPlayer(String s) {
        return redissonClient.getMap(PLAYERS_MAP).containsKey(s);
    }

    @Override
    public boolean isLoadedPlayer(UUID uuid) {
        return redissonClient.getMap(PLAYERS_MAP).containsValue(uuid.toString());
    }

    @Override
    public CompletableFuture<String> getAsyncPlayerOriginName(UUID uuid) {
        return Database.players().findNameAsync(uuid).thenApply(name -> name.orElse(null));
    }

    @Override
    public String getPlayerOriginName(UUID uuid) {
        return Database.players().findName(uuid).orElse(null);
    }

    @Override
    public UUID getCurrentProfile(UUID uuid) {
        return null;
    }

    @Override
    public UUID getCurrentProfile(String s) {
        return null;
    }

    /** {@return the players who have left, but whose inventory is not saved yet by the game server} */
    public static Cache<UUID, Integer> getQueuedDisconnectPlayers() {
        return queuedDisconnectPlayers;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.moderator;

import eu.snk.common.redis.keys.ModeratorRedis;
import eu.snk.common.database.model.ModeratorTemplate;
import eu.snk.common.database.Database;
import eu.snk.api.manager.redisson.template.RedissonTemplate;
import eu.snk.api.moderators.ModLogs;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.redis.Redis;

import java.util.List;
import java.util.UUID;

/** Connected moderator, whose state is in Redis. */
public class NetworkPlayerModerator implements SnkPlayerModerator {
    private RedissonTemplate<ModeratorRedis> playerRedis;

    private final UUID uuid;

    /**
     * Load a moderator from the database when he joins the network.
     *
     * @param uuid unique id of the player
     * @param name name of the player
     */
    public NetworkPlayerModerator(UUID uuid, String name) {
        this.uuid = uuid;
        this.initModerator(name, uuid);
    }

    /**
     * Use a moderator who is already loaded.
     *
     * @param uuid unique id of the player
     */
    public NetworkPlayerModerator(UUID uuid) {
        this.uuid = uuid;
        this.playerRedis = Redis.template(ModeratorRedis.class, uuid.toString()).setupCache(ModeratorTemplate.class);
    }

    @Override
    public void initModerator(String name, UUID uuid) {
        this.playerRedis = Redis.template(ModeratorRedis.class, uuid.toString()).setupModel(Database.players().findModerator(uuid));
        Redis.client().getMap(NetworkModeratorManager.MODERATORS_MAP).put(uuid.toString(), name);
    }

    @Override
    public boolean hasCible() {
        return !playerRedis.getString(ModeratorRedis.MODERATOR_CIBLE).equals("none");
    }

    @Override
    public String getCible() {
        return playerRedis.getString(ModeratorRedis.MODERATOR_CIBLE);
    }

    @Override
    public String toJson() {
        return null;
    }

    @Override
    public String getName() {
        return NetworkModeratorManager.getRawMap().get(uuid.toString());
    }

    @Override
    public boolean isVanish() {
        return playerRedis.getBoolean(ModeratorRedis.MODERATOR_VANISH);
    }

    @Override
    public void setVanish(boolean b) {
        playerRedis.setBoolean(ModeratorRedis.MODERATOR_VANISH, b);
    }

    @Override
    public void setMod(boolean b) {
        playerRedis.setBoolean(ModeratorRedis.MODERATOR_MOD, b);
    }

    @Override
    public void setCible(String s) {
        playerRedis.setString(ModeratorRedis.MODERATOR_CIBLE, s);
    }

    @Override
    public List<ModLogs> getLastLogs() {
        return null;
    }

    @Override
    public void disconnectModerator() {
        playerRedis.clearCache();
        Redis.client().getMap(NetworkModeratorManager.MODERATORS_MAP).remove(uuid.toString());
    }

    @Override
    public boolean isModeratorMod() {
        return playerRedis.getBoolean(ModeratorRedis.MODERATOR_MOD);
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public SnkPlayer getSnkPlayer() {
        return new NetworkPlayer(uuid);
    }

    @Override
    public long getMemberId() {
        return 0;
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }
}

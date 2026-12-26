/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players;

import eu.snk.common.redis.keys.NameableRedis;
import eu.snk.common.database.model.NameablePlayerTemplate;
import eu.snk.common.database.Database;
import eu.snk.api.manager.redisson.template.RedissonTemplate;
import eu.snk.api.players.SnkNameablePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.redis.Redis;

import java.util.UUID;

/** Nickname of a connected player, kept in Redis. */
public class NameablePlayer implements SnkNameablePlayer {
    /**
     * Load the nickname of a player.
     *
     * @param uuid unique id of the player
     * @return the nickname
     */
    public static NameablePlayer getPlayer(UUID uuid) {
        return new NameablePlayer(uuid);
    }

    /** Redis map of the loaded nicknames, by unique id. */
    public static final String REDIS_KEY = "nameable/map";

    private final UUID uuid;

    private final RedissonTemplate<NameableRedis> nameableRedis;

    /**
     * Load the nickname of a player.
     *
     * @param snkPlayer connected player
     */
    public NameablePlayer(SnkPlayer snkPlayer) {
        this(snkPlayer.getUUID());
    }

    /**
     * Load the nickname of a player, from Redis if possible, from the database otherwise.
     *
     * @param uuid unique id of the player
     */
    public NameablePlayer(UUID uuid) {
        this.uuid = uuid;

        if (exists(uuid)) { // Is already loaded in redis
            this.nameableRedis = Redis.template(NameableRedis.class, uuid.toString()).setupCache(NameablePlayerTemplate.class);
            return;
        }

        NameablePlayerTemplate model = Database.players().findNickname(uuid);

        this.nameableRedis = Redis.template(NameableRedis.class, uuid.toString()).setupModel(model);
        Redis.client().getMap(REDIS_KEY).put(uuid.toString(), model.getNickname());
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    @Override
    public String getNickname() {
        return nameableRedis.getString(NameableRedis.MEMBER_NICKNAME);
    }

    @Override
    public String getNicknameRawSkin() {
        return nameableRedis.getString(NameableRedis.MEMBER_SKIN);
    }

    @Override
    public long getNicknamePower() {
        return nameableRedis.getLong(NameableRedis.MEMBER_POWER);
    }

    @Override
    public String getNicknameHistory() {
        return nameableRedis.getString(NameableRedis.MEMBER_NICKNAME_HISTORY);
    }

    @Override
    public void setNickname(String s) {
        nameableRedis.setString(NameableRedis.MEMBER_NICKNAME, s);
    }

    @Override
    public void clearNickname() {
        nameableRedis.setString(NameableRedis.MEMBER_NICKNAME, "none");
    }

    @Override
    public void setNicknamePower(long l) {
        nameableRedis.setLong(NameableRedis.MEMBER_POWER, l);
    }

    @Override
    public void setNicknameHistory(String s) {
        nameableRedis.setString(NameableRedis.MEMBER_NICKNAME_HISTORY, s);
    }

    @Override
    public void addNicknameHistory(String s) {}

    @Override
    public void setNicknameRawSkin(String s) {
        nameableRedis.setString(NameableRedis.MEMBER_SKIN, s);
    }

    @Override
    public void clear() {
        nameableRedis.clearCache();

        Redis.client().getMap(REDIS_KEY).remove(uuid.toString());
    }

    @Override
    public boolean exists() {
        return nameableRedis != null && exists(uuid);
    }

    /**
     * Check if the nickname of a player is loaded.
     *
     * @param uuid unique id of the player
     * @return if it is in Redis
     */
    public static boolean exists(UUID uuid) {
        return Redis.reader().getMap(REDIS_KEY).containsKey(uuid.toString());
    }
}

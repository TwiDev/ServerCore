/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.moderator;

import eu.snk.api.SnkAPI;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.ModLogs;
import eu.snk.api.moderators.ModeratorManager;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.common.redis.Redis;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.util.Collection;
import java.util.UUID;

/** Finds the connected moderators, listed in Redis. */
public class NetworkModeratorManager implements ModeratorManager {
    /** Redis map: uuid of the connected moderators -> name. */
    public static final String MODERATORS_MAP = "moderator/map";

    private final RedissonClient redissonClient;

    /** Create the manager. The connection to Redis must be opened. */
    public NetworkModeratorManager() {
        this.redissonClient = Redis.reader();
    }

    @Override
    public SnkPlayerModerator loadModerator(SnkPlayer snkPlayer) {
        if (!isModerator(snkPlayer)) return null;
        if (isLoaded(snkPlayer.getUUID())) return getModerator(snkPlayer);
        return new NetworkPlayerModerator(snkPlayer.getUUID(), snkPlayer.getName());
    }

    @Override
    public SnkPlayerModerator getModerator(String s) {
        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(s);
        return getModerator(snkPlayer);
    }

    @Override
    public SnkPlayerModerator getModerator(SnkPlayer snkPlayer) {
        if (snkPlayer == null || snkPlayer.getPower() < RankList.MODERATOR.getPower()) return null;
        return getModerator(snkPlayer.getUUID());
    }

    @Override
    @Deprecated
    public SnkPlayerModerator getModerator(long l) {
        return null;
    }

    @Override
    public SnkPlayerModerator getModerator(UUID uuid) {
        if (!isLoaded(uuid)) return null;
        return new NetworkPlayerModerator(uuid);
    }

    @Override
    public Collection<Long> getLoadedModerator() {
        return null;
    }

    @Override
    public void sendToModerators(TextComponentBuilder textComponentBuilder) {
        redissonClient.getMap(MODERATORS_MAP).values().forEach(o -> textComponentBuilder.sendTo(o.toString()));
    }

    @Override
    public ModLogs generateModLogs(SnkPlayerModerator snkPlayerModerator, String s, String s1) {
        return null;
    }

    @Override
    public boolean isModerator(SnkPlayer snkPlayer) {
        return snkPlayer.getRank().getPower() >= RankList.MODERATOR.getPower();
    }

    @Override
    public boolean isModerator(UUID uuid) {
        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(uuid);
        if (snkPlayer == null) return false;
        return isModerator(snkPlayer);
    }

    @Override
    @Deprecated
    public boolean isModerator(long l) {
        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(l);
        if (snkPlayer == null) return false;
        return isModerator(snkPlayer);
    }

    @Override
    public boolean isModerator(String s) {
        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(s);
        if (snkPlayer == null) return false;
        return isModerator(snkPlayer);
    }

    /**
     * Check if a moderator is connected.
     *
     * @param memberId unique id of the player
     * @return if his state is in Redis
     */
    public boolean isLoaded(UUID memberId) {
        return redissonClient.getMap(MODERATORS_MAP).containsKey(memberId.toString());
    }

    /** {@return the name of the connected moderators, by unique id} */
    public static RMap<String, String> getRawMap() {
        return Redis.reader().getMap(MODERATORS_MAP);
    }
}

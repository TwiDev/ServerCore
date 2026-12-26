/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.data.utils;

/**
 * Kinds of objects kept in Redis. The name of the constant is the first part of their keys.
 *
 * @see eu.snk.api.manager.redisson.template.RedissonTemplate
 */
public enum DataType {
    /** State of a moderator. */
    MODERATOR,
    /** Account or game profile of a player. */
    PLAYER,
    /** Game profile. */
    PROFILE,
    /** Running server. */
    SERVER,
    /** Squad. */
    CLAN,
    /** Temporary data. */
    CACHE,
    /** Group of players. */
    PARTY,
    /** Any other data. */
    OTHER,
    /** Friends. */
    RELATIONSHIP,
    /** Nickname of a player. */
    NICK;

    /** {@return the first part of the keys, for example {@code player/}, empty for {@link #OTHER}} */
    public String getPath() {
        return this == OTHER ? "" : name().toLowerCase() + "/";
    }
}

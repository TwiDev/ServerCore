/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.redis.keys;

import eu.snk.api.data.utils.DataType;
import eu.snk.api.manager.redisson.template.RedissonTemplate;

/**
 * Data of a connected player. The keys {@code MEMBER_*} are saved in {@code members} and {@code members_wallet}, the others only exist
 * while the player is connected.
 */
@RedissonTemplate.RedisKey(type = DataType.PLAYER)
public enum PlayerRedis {
    /** Name of the player. */
    MEMBER_NAME,
    /** Power of the rank. */
    MEMBER_POWER,
    /** End of the rank. */
    MEMBER_POWER_RESET,
    /** Name of the squad. */
    MEMBER_SCAD,
    /** Requests to join a squad. */
    MEMBER_SCAD_CLOSED,
    /** Game profiles. */
    MEMBER_PROFILES,
    /** Settings. */
    MEMBER_SETTINGS,
    /** Items bought in the store. */
    MEMBER_STORE_DATA,
    /** Money bought in the store. */
    MEMBER_SOLDE,
    /** Money earned in game. */
    MEMBER_COINS,
    /** 1 if the player uses his nickname. */
    MEMBER_NICKNAME_ACTIVATE,
    /** Name of the squad which invited the player. Expires after a few seconds. */
    WAITING_SQUAD,
    /** Id of the game profile currently used. */
    ACTIVE_PROFILE,
    /** Friends: id of the relationship and name of the friend. */
    RELATIONSHIPS,
    /** Friend requests received: id of the relationship and name of the sender. */
    WAITING_RELATIONSHIPS,
    /** Name of the server where the player is. */
    SERVER
}

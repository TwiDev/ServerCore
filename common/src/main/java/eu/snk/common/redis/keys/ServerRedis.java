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
 * State of a running server, saved in {@code servers_list}.
 */
@RedissonTemplate.RedisKey(type = DataType.SERVER)
public enum ServerRedis {
    /** Name of the server. */
    SERVER_NAME,
    /** Maximum number of players. */
    SERVER_LIMIT,
    /** Power needed to join. */
    SERVER_ACCESS,
    /** Kind of server. */
    SERVER_TYPE,
    /** State of the server. */
    SERVER_STATUS,
    /** IP address. */
    SERVER_ADDRESS,
    /** Port. */
    SERVER_PORT,
    /** Unique ids of the connected players. Not saved. */
    SERVER_PLAYERS
}

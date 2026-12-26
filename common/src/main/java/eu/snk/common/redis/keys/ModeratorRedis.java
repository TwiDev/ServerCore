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
 * State of a connected moderator, saved in {@code moderator}.
 */
@RedissonTemplate.RedisKey(type = DataType.MODERATOR)
public enum ModeratorRedis {
    /** Unique id of the player. */
    MODERATOR_UUID,
    /** If the moderation mode is enabled. */
    MODERATOR_MOD,
    /** If the moderator is invisible. */
    MODERATOR_VANISH,
    /** Name of the watched player. */
    MODERATOR_CIBLE
}

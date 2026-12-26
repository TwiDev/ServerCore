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
 * Nickname of a connected player, saved in {@code member_nameable}.
 */
@RedissonTemplate.RedisKey(type = DataType.NICK)
public enum NameableRedis {
    /** Nickname. */
    MEMBER_NICKNAME,
    /** Texture and signature of the skin. */
    MEMBER_SKIN,
    /** Power of the displayed rank. */
    MEMBER_POWER,
    /** Nicknames used before. */
    MEMBER_NICKNAME_HISTORY
}

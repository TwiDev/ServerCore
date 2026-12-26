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
 * Data of the game profile currently used by a player, saved in {@code members_data} and {@code members_job}.
 */
@RedissonTemplate.RedisKey(type = DataType.PLAYER)
public enum ProfileRedis {
    /** If the inventory of the player is synchronized between the servers. Not saved. */
    MEMBER_SYNC,
    /** Areas already discovered. */
    MEMBER_AREAS,
    /** Recipes already unlocked. */
    MEMBER_RECIPES,
    /** State of the quests. */
    MEMBER_QUESTS_DATA,
    /** Level of each job. */
    JOB_LEVELS,
    /** Experience of the miner. */
    JOB_MINER,
    /** Experience of the hunter. */
    JOB_HUNTER,
    /** Experience of the fisher. */
    JOB_FISHER,
    /** Experience of the soldier. */
    JOB_SOLDIER,
    /** Experience of the farmer. */
    JOB_FARMER,
    /** Experience of the lumberjack. */
    JOB_LUMBERJACK,
    /** Rewards already claimed. */
    JOB_DATA
}

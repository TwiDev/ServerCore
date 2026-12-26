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
 * Data of a squad in use, saved in {@code members_squad}.
 */
@RedissonTemplate.RedisKey(type = DataType.CLAN)
public enum SquadRedis {
    /** Name of the squad. */
    SQUAD_NAME,
    /** Money of the bank. */
    SQUAD_SOLDE,
    /** Members and upgrades. */
    SQUAD_DATA,
    /** House of the squad. */
    SQUAD_HOUSE,
    /** Permissions of each rank. */
    SQUAD_PERMS,
    /** Parameters chosen by the leader. */
    SQUAD_PARAMETERS,
    /** Level. */
    SQUAD_LEVEL,
    /** Experience. */
    SQUAD_XP,
    /** Achievements in progress. */
    SQUAD_CURRENT_ACHIEVEMENTS,
    /** Completed achievements. */
    SQUAD_COMPLETED_ACHIEVEMENTS,
    /** Requests of the players who want to join. */
    SQUAD_REQUESTS,
    /** Description. */
    SQUAD_DESCRIPTION
}

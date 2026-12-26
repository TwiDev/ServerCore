/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.cache;

/** Why a value is removed from a {@link TTLMapCache}. */
public enum RemoveCacheReason {

    /** Its time is over. */
    EXPIRED,
    /** Its key was deleted. */
    DELETED,
    /** It was removed by the code. */
    REMOVED,
    /** The cache was emptied. */
    REMOVED_ALL,
    /** Any other reason. */
    CUSTOM

}

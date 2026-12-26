/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.limbo;

/** Place of a player in a queue. */
public enum LimboRequestPriority {

    /** Ordinary player. */
    NORMAL,
    /** Player with a rank of the store. */
    PREMIUM,
    /** Member of the staff. */
    ADMIN

}

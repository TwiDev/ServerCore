/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

/** Orders of the list of the squads. */
public enum SquadComparator {

    /** Different at each request. */
    RANDOM,
    /** By number of members. Not available yet. */
    PLAYERS,
    /** By number of killed titans. Not available yet. */
    TITANS,
    /** Highest level first. */
    LEVELS,
    /** Richest bank first. */
    BANK

}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

import eu.snk.api.rank.RankList;

/** Finds the ranks from their power. */
public final class Ranks {
    private Ranks() {}

    /**
     * Get the rank matching a power exactly.
     *
     * @param power power of the rank
     * @return the rank, or null if there is none
     */
    public static RankList fromPower(long power) {
        for (RankList rank : RankList.values()) {
            if (rank.getPower() == power) return rank;
        }

        return null;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

/** Boosters which multiply what the players of a server earn. */
public enum NetworkBoost {
    /** Twice as much soldier experience. */
    SOLDIER_BOOSTER_2(2),
    /** Twice as much job experience. */
    JOBS_BOOSTER_2(2),
    /** Twice as much in the dungeons. */
    DUNGEON_BOOSTER_2(2),
    /** The dungeons are free. */
    FREE_DUNGEON_BOOSTER(1),
    /** One and a half times as much. */
    OPEN_BOOSTER_1_5(1.5);

    final double boost;

    NetworkBoost(double boost) {
        this.boost = boost;
    }

    /** {@return the multiplier} */
    public double getBoost() {
        return boost;
    }
}

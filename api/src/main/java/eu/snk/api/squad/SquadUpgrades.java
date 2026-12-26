/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import lombok.Getter;

/** Upgrades that a squad can buy. */
public enum SquadUpgrades {
    /** Maximum number of members. */
    PLAYERS(1500, 10, 15, 20, 25, 30);

    /** Price of one unit of the upgrade. */
    @Getter private final int price;

    /** Value of the new squads. */
    @Getter private final int defaultValue;

    /** Value of the last level. */
    @Getter private final int maxValue;

    /** Value of the upgrade at each level. */
    @Getter private final int[] values;

    SquadUpgrades(int price, int... values) {
        this.values = values;
        this.price = price;
        this.defaultValue = values[0];
        this.maxValue = values[values.length - 1];
    }

    /**
     * Read the value at a level.
     *
     * @param index level, from 0
     * @return the value, or -1 if the level does not exist
     */
    public int getValue(int index) {
        if (values.length <= index) {
            return -1;
        }

        return values[index];
    }

    /**
     * Compute the price of a level.
     *
     * @param index level, from 0
     * @return the price
     */
    public int getPrice(int index) {
        return this.getValue(index) * price;
    }
}

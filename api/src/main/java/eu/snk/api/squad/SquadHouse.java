/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

/** House of a squad. The feature was planned but never finished: a squad has no house. */
public class SquadHouse {
    /** {@return if the squad has a house} */
    public boolean hasHome() {
        return false;
    }

    /** {@return the X coordinate} */
    public double getX() {
        return 0;
    }

    /** {@return the Y coordinate} */
    public double getY() {
        return 0;
    }

    /** {@return the Z coordinate} */
    public double getZ() {
        return 0;
    }

    /** {@return the server where the house is, or null} */
    public String getServer() {
        return null;
    }

    /** {@return the world where the house is, or null} */
    public String getWorld() {
        return null;
    }
}

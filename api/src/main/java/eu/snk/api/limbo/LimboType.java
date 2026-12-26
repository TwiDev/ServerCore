/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.limbo;

/** Why a player is in the limbo. */
public enum LimboType {

    /** He waits for a place on a server. */
    QUEUE,
    /** He is away. Not used yet. */
    AFK,
    /** He must log in. Not used yet. */
    AUTH

}

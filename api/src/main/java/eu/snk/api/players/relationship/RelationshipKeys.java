/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.relationship;

/** Values of a {@link Relationship}. */
public enum RelationshipKeys {
    /** Identifier. */
    ID,
    /** Unique id of the player who sent the request. */
    PLAYER_1_UUID,
    /** Unique id of the player who received the request. */
    PLAYER_2_UUID,
    /** Name of the player who sent the request. */
    PLAYER_1_NAME,
    /** Name of the player who received the request. */
    PLAYER_2_NAME,
    /** Friends or request. */
    TYPE,
    /** Date of the request. */
    CREATED_AT;
}

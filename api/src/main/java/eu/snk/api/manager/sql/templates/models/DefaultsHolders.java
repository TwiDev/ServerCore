/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql.templates.models;

import eu.snk.api.manager.sql.templates.SQLPlaceHolders;

/**
 * Placeholders shared by several tables.
 */
public enum DefaultsHolders implements SQLPlaceHolders {
    /** Name of the player. */
    PLAYER_NAME,
    /** Unique id of the player, as text. */
    PLAYER_UUID,
    /** Name of the squad. */
    SQUAD_NAME,
    /** Identifier of the row. */
    ID,
    /** No placeholder: the value is constant. */
    NONE
}

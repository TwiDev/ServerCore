/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.util;

/** Why a player is removed from the network. */
public enum DisconnectReason {

    /** Kicked by a moderator. */
    KICK,
    /** Banned by a moderator. */
    BAN,
    /** Warned by a moderator. */
    WARN,
    /** The server has crashed. */
    CRASH,
    /** The connection is not valid. */
    BAD,
    /** The data of the player could not be loaded. */
    ERROR,
    /** Any other reason. */
    OTHER

}

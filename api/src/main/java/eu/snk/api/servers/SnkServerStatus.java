/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** States of a server. */
@Getter
@AllArgsConstructor
public enum SnkServerStatus {
    /** Open to the players. */
    ONLINE(true),
    /** Stopped. */
    OFFLINE(false),
    /** Does not answer yet. */
    PINGING(false),
    /** Closed to the players. */
    MAINTENANCE(false);

    /** If the players can join the server. */
    final boolean canAccess;
}

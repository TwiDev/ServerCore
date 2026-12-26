/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.balancer;

import eu.snk.api.servers.SnkServerType;

/** Virtual servers which send the players to a real server. */
public enum ServerBalancer {
    /** Sends the players to a lobby. */
    LOBBY(SnkServerType.LOBBY, true),
    /** Sends the players to the game if they asked for it, to a lobby otherwise. */
    QUEUE(SnkServerType.QUEUE, true);

    private final SnkServerType serverType;
    private final boolean isRestricted;

    ServerBalancer(SnkServerType serverType, boolean isRestricted) {
        this.serverType = serverType;
        this.isRestricted = isRestricted;
    }

    /** {@return if the players cannot choose the real server} */
    public boolean isRestricted() {
        return isRestricted;
    }

    /** {@return the kind of the real servers} */
    public SnkServerType getServerType() {
        return serverType;
    }
}

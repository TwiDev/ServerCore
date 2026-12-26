/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.groups;

import eu.snk.api.servers.SnkServerType;

/** Servers of the same kind. */
public class ServersGroup {
    private static final boolean DEFAULT_SERVER_MAINTENANCE = false;
    private static final int DEFAULT_SERVER_SLOTS = 100;
    private static final int DEFAULT_SERVER_POWER = 0;

    private final SnkServerType serverType;

    /**
     * Create a group.
     *
     * @param serverType kind of servers
     */
    public ServersGroup(SnkServerType serverType) {
        this.serverType = serverType;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers;

import eu.snk.api.servers.utils.ServerIP;

import java.util.List;

/** Finds and registers the servers of the network. */
public interface SnkServerManager {
    /** {@return every running server} */
    List<SnkServer> getListServer();

    /**
     * Find the servers of one kind.
     *
     * @param serverType kind of server
     * @return the running servers
     */
    List<SnkServer> getListServer(SnkServerType serverType);

    /**
     * Check if a server is running.
     *
     * @param name name of the server, or null
     * @return if the server is registered
     */
    boolean isServerExist(String name);

    /**
     * Find a server.
     *
     * @param name name of the server
     * @return the server, or null if it is not registered
     */
    SnkServer getServer(String name);

    /**
     * Register a server with the default number of players.
     *
     * @param name name of the server
     * @param ipInfo address of the server
     * @param type kind of server
     * @return the registered server, or null if the name or the address is missing
     */
    SnkServer initServer(String name, ServerIP ipInfo, SnkServerType type);
    /**
     * Register a server.
     *
     * @param name name of the server
     * @param ipInfo address of the server
     * @param type kind of server
     * @param limit maximum number of players
     * @return the registered server, or null if the name or the address is missing
     */
    SnkServer initServer(String name, ServerIP ipInfo, SnkServerType type, int limit);
}

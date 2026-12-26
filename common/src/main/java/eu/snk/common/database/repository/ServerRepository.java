/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.repository;

import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.database.Database;
import eu.snk.common.database.model.ServerTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Requests about the running servers.
 */
public class ServerRepository {
    /**
     * Find a server by name, or register it.
     *
     * @param name name of the server
     * @param type kind of server
     * @param limit maximum number of players
     * @param address IP address and port
     * @return the existing or created row
     */
    public ServerTemplate findOrCreate(String name, SnkServerType type, int limit, ServerIP address) {
        Map<SQLPlaceHolders, Object> values = new HashMap<>();
        values.put(ServerTemplate.PlaceHolder.NAME, name);
        values.put(ServerTemplate.PlaceHolder.TYPE, type.toString());
        values.put(ServerTemplate.PlaceHolder.LIMIT, limit);
        values.put(ServerTemplate.PlaceHolder.ADDRESS, address.getIp());
        values.put(ServerTemplate.PlaceHolder.PORT, address.getPort());

        return Database.table(ServerTemplate.class, new SQLPlaceHolder(values)).findOrCreate();
    }

    /**
     * Remove a stopped server.
     *
     * @param id identifier of the server
     */
    public void delete(long id) {
        Database.<ServerTemplate, Long>table(ServerTemplate.class).delete(id);
    }
}

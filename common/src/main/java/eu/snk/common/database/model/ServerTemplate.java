/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.servers.SnkServerStatus;
import lombok.Getter;

/**
 * Table {@code servers_list}: one row for each running server. The row is deleted when the server stops.
 */
@Getter
public class ServerTemplate extends SQLTemplate {
    /** Name of the server. */
    @SQLColumn(columnName = "server_name", primaryColumn = true) private SQLValue<String> name = new SQLValue<>(PlaceHolder.NAME);

    /** Maximum number of players. */
    @SQLColumn(columnName = "server_limit") private SQLValue<Long> limit = new SQLValue<>(PlaceHolder.LIMIT);

    /** Power needed to join the server. */
    @SQLColumn(columnName = "server_access") private long access = 0;

    /** Kind of server, see {@link eu.snk.api.servers.SnkServerType}. */
    @SQLColumn(columnName = "server_type") private SQLValue<String> type = new SQLValue<>(PlaceHolder.TYPE);

    /** State of the server, see {@link SnkServerStatus}. */
    @SQLColumn(columnName = "server_status") private String status = SnkServerStatus.ONLINE.toString();

    /** IP address. */
    @SQLColumn(columnName = "server_address") private SQLValue<String> address = new SQLValue<>(PlaceHolder.ADDRESS);

    /** Port. */
    @SQLColumn(columnName = "server_port") private SQLValue<Long> port = new SQLValue<>(PlaceHolder.PORT);

    /**
     * Create a row with the default values.
     */
    public ServerTemplate() {
        super("server_id", "servers_list");
    }

    /**
     * Values given when a server starts.
     */
    public enum PlaceHolder implements SQLPlaceHolders {
        /** Name of the server. */
        NAME,
        /** Kind of server. */
        TYPE,
        /** IP address. */
        ADDRESS,
        /** Port. */
        PORT,
        /** Maximum number of players. */
        LIMIT
    }
}

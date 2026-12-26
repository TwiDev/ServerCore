/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers;

import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.drivers.sql.SQLConnection;

import java.util.function.Function;

/**
 * Data stores supported by the API. Each constant knows how to open its own connection.
 */
public enum DriverType {
    /** Durable data: profiles, sanctions, squads, friends. */
    MYSQL(SQLConnection::new),

    /** Live data shared between the servers, and messages between them. */
    REDISSON(RedissonConnection::new);

    private final Function<DriverConfig, Driver> factory;

    DriverType(Function<DriverConfig, Driver> factory) {
        this.factory = factory;
    }

    /**
     * Open a new connection to this kind of data store.
     *
     * @param config address and credentials
     * @return the connected driver
     */
    Driver connect(DriverConfig config) {
        return factory.apply(config);
    }
}

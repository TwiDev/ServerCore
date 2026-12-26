/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager;

import eu.snk.api.drivers.Driver;
import eu.snk.api.drivers.Drivers;
import lombok.Getter;

/**
 * Base of the classes which read and write objects through a {@link Driver}.
 *
 * @param <T> driver used by the manager
 */
public abstract class DriverManager<T extends Driver> {
    /** Opened connection. */
    @Getter private final Drivers<T> driver;

    /**
     * Use an opened connection.
     *
     * @param driver opened connection
     */
    protected DriverManager(Drivers<T> driver) {
        this.driver = driver;
    }
}

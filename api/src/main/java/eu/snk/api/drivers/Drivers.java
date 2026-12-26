/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers;

import lombok.Getter;

/**
 * Holds one opened {@link Driver}. The managers receive this object to know which connection to use.
 *
 * <pre>{@code
 * Drivers<SQLConnection> sql = new Drivers<>(new Environment(DriverType.MYSQL, "sql.properties"));
 * sql.get().query("SELECT 1");
 * }</pre>
 *
 * @param <T> class of the driver, which must match the {@link DriverType} of the configuration
 */
public class Drivers<T extends Driver> {
    /** Address and credentials used to open the connection. */
    @Getter private final DriverConfig driverConfig;

    private final T driver;

    /**
     * Open the connection described by a configuration.
     *
     * @param driverConfig address, credentials and type of the data store
     */
    @SuppressWarnings("unchecked")
    public Drivers(DriverConfig driverConfig) {
        this.driverConfig = driverConfig;
        this.driver = (T) driverConfig.getDriverType().connect(driverConfig);
    }

    /**
     * Use a connection which is already opened.
     *
     * @param driver connected driver
     */
    public Drivers(T driver) {
        this.driverConfig = driver.getDriverConfig();
        this.driver = driver;
    }

    /** {@return the connected driver} */
    public T get() {
        return driver;
    }
}

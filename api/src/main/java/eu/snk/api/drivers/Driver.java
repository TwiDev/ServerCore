/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers;

import lombok.Getter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.logging.Logger;

/**
 * Connection to an external data store (MySQL, Redis).
 *
 * <p>A driver only knows how to connect and how to send requests. The classes of {@code eu.snk.api.manager} are built on top of it to
 * read and write objects.
 *
 * @see Drivers
 */
@Getter
public abstract class Driver {
    /** Kind of data store, read from the {@link DriverInfo} annotation. */
    private final DriverType type;

    /** Address and credentials of the data store. */
    private final DriverConfig driverConfig;

    /** Logger of the driver. */
    protected final Logger logs;

    /**
     * Prepare the driver. The subclass must open the connection.
     *
     * @param driverConfig address and credentials of the data store
     * @throws IllegalStateException if the class is not annotated with {@link DriverInfo}
     */
    protected Driver(DriverConfig driverConfig) {
        DriverInfo info = this.getClass().getAnnotation(DriverInfo.class);
        if (info == null) {
            throw new IllegalStateException(getClass().getName() + " must be annotated with @DriverInfo");
        }

        this.type = info.type();
        this.driverConfig = driverConfig;
        this.logs = Logger.getLogger(getClass().getSimpleName());
    }

    /**
     * Open the connection to the data store.
     */
    public abstract void initConnection();

    /**
     * Close the connection to the data store.
     */
    public abstract void closeConnection();

    /**
     * Declares which kind of data store a {@link Driver} connects to.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface DriverInfo {
        /** {@return the kind of data store} */
        DriverType type();
    }
}

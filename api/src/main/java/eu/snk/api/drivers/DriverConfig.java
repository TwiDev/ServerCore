/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers;

import eu.snk.api.environment.EnvVar;
import lombok.Getter;

import java.util.EnumMap;
import java.util.Map;

/**
 * Address and credentials of a data store.
 *
 * @see eu.snk.api.environment.Environment to read them from a {@code .properties} file
 */
public class DriverConfig {
    /** Kind of data store to connect to. */
    @Getter private final DriverType driverType;

    private final Map<EnvVar, Object> settings = new EnumMap<>(EnvVar.class);

    /**
     * Create an empty configuration, to fill with {@link #setVar(EnvVar, Object)}.
     *
     * @param driverType kind of data store
     */
    public DriverConfig(DriverType driverType) {
        this.driverType = driverType;
    }

    /**
     * Create a configuration from existing settings.
     *
     * @param driverType kind of data store
     * @param settings value of each setting
     */
    public DriverConfig(DriverType driverType, Map<EnvVar, ?> settings) {
        this(driverType);

        this.settings.putAll(settings);
    }

    /**
     * Change a setting.
     *
     * @param setting setting to change
     * @param value new value
     */
    public void setVar(EnvVar setting, Object value) {
        settings.put(setting, value);
    }

    /**
     * {@return if the setting has a value}
     *
     * @param setting setting to check
     */
    public boolean has(EnvVar setting) {
        return settings.get(setting) != null;
    }

    /**
     * {@return the value as text}
     *
     * @param setting setting to read
     * @throws IllegalStateException if the setting is missing
     */
    public String getString(EnvVar setting) {
        Object value = settings.get(setting);
        if (value == null) {
            throw new IllegalStateException("Missing setting \"" + setting + "\" for the " + driverType + " connection");
        }

        return value.toString();
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.environment;

import eu.snk.api.drivers.DriverConfig;
import eu.snk.api.drivers.DriverType;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;

/**
 * Configuration of a data store read from a {@code .properties} file. The files are kept outside of the project, so the credentials
 * are never committed.
 *
 * <pre>
 * sql-host=localhost
 * sql-port=3306
 * sql-database=snk
 * sql-username=user
 * sql-password=secret
 * </pre>
 */
public class Environment extends DriverConfig {
    /**
     * Read a configuration file.
     *
     * @param driverType kind of data store: only the settings of this type are read
     * @param path path of the file
     * @throws IllegalStateException if the file cannot be read
     */
    public Environment(DriverType driverType, String path) {
        super(driverType);

        try {
            PropertiesConfiguration file = new PropertiesConfiguration(path);

            for (EnvVar setting : EnvVar.values()) {
                Object value = file.getProperty(setting.toString());

                if (setting.getType() == driverType && value != null) {
                    this.setVar(setting, value);
                }
            }
        } catch (ConfigurationException e) {
            throw new IllegalStateException("Unable to read the configuration file " + path, e);
        }
    }
}

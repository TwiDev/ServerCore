/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.tools.properties;

import eu.snk.tools.ToolsFile;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;

import java.lang.reflect.Field;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads {@code .properties} files as Java objects.
 */
public class PropertiesLib {
    private static final Logger LOGGER = Logger.getLogger(PropertiesLib.class.getSimpleName());

    /**
     * Read a file. The key of a field is its name in lower case, with dots in place of the underscores: the field {@code GIT_BRANCH}
     * contains the value of {@code git.branch}.
     *
     * @param type class of the object. Its fields are texts, and it needs a constructor without parameter
     * @param file file to read
     * @param <T> class of the object
     * @return the object, or null if the file cannot be read
     */
    public <T> T read(Class<T> type, ToolsFile file) {
        try {
            PropertiesConfiguration properties = new PropertiesConfiguration(file.getFile());
            T object = type.getDeclaredConstructor().newInstance();

            for (Field field : type.getDeclaredFields()) {
                field.setAccessible(true);
                field.set(object, properties.getString(field.getName().toLowerCase().replace('_', '.')));
            }

            return object;
        } catch (ConfigurationException | ReflectiveOperationException e) {
            LOGGER.log(Level.WARNING, "Unable to read " + file.getFile(), e);
            return null;
        }
    }
}

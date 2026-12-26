/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.tools.yaml;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.CustomClassLoaderConstructor;
import org.yaml.snakeyaml.introspector.BeanAccess;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads the YAML resources of a plugin as Java objects.
 */
public class YamlLib {
    private static final Logger LOGGER = Logger.getLogger(YamlLib.class.getSimpleName());

    /**
     * Read a resource.
     *
     * @param name path of the resource
     * @param loader class loader of the plugin
     * @param type class of the object. The keys of the file are the names of its fields
     * @param <T> class of the object
     * @return the object, or null if the resource does not exist or cannot be read
     */
    public <T> T read(String name, ClassLoader loader, Class<T> type) {
        try (InputStream resource = loader.getResourceAsStream(name)) {
            if (resource == null) return null;

            Yaml yaml = new Yaml(new CustomClassLoaderConstructor(loader, new LoaderOptions()));
            yaml.setBeanAccess(BeanAccess.FIELD);

            return yaml.loadAs(new InputStreamReader(resource, StandardCharsets.UTF_8), type);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Unable to read the resource " + name, e);
            return null;
        }
    }
}

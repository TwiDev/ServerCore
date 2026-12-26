/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.properties;

import java.util.logging.Level;
import eu.snk.spigot.CoreSpigot;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;

/** Keys read in the file {@code server.properties}. The first ones were added by SNK France, the others belong to Minecraft. */
public enum ServerProperties {
    /** Maximum number of players displayed to the network. */
    SLOTS("slots"),
    /** Slots added for the premium players. Not used yet, see {@link eu.snk.common.servers.Server#PREMIUM_SLOTS}. */
    PREMIUM_SLOTS("premium-slots"),
    /** Name of the server on the network. */
    SERVER_NAME("server-name"),
    /** Kind of server, see {@link eu.snk.api.servers.SnkServerType}. */
    SERVER_TYPE("server-type"),
    /** Maximum number of players of Minecraft. */
    MAX_PLAYERS("max-players"),
    /** Address of the server. */
    SERVER_IP("server-ip"),
    /** Port of the server. */
    SERVER_PORT("server-port"),
    /** Address of the resource pack. */
    RESOURCE_PACK("resource-pack"),
    /** SHA-1 of the resource pack. */
    RESOURCE_PACK_SHA("resource-pack-sha1"),
    /** If only the listed players can join. */
    WHITELIST("white-list"),
    /** If Minecraft checks the identity of the players. */
    ONLINE_MODE("online-mode");

    final String key;

    ServerProperties(String key) {
        this.key = key;
    }

    /** {@return the key in the file} */
    public String getKey() {
        return key;
    }

    /** Content of the file. */
    public static class Properties {
        PropertiesConfiguration configuration = null;

        /**
         * Read the file.
         *
         * @param plugin plugin which reads it
         */
        public Properties(JavaPlugin plugin) {
            try {
                this.configuration =
                        new PropertiesConfiguration(plugin.getServer().getWorldContainer().getAbsolutePath() + "/server.properties");
            } catch (ConfigurationException e) {
                plugin.getLogger().log(Level.SEVERE, "Unable to read server.properties", e);
            }
        }

        /** {@return if the file was read} */
        public boolean exists() {
            return configuration != null;
        }

        /**
         * Check if a key is in the file.
         *
         * @param properties key to read
         * @return if the key exists
         */
        public boolean contains(ServerProperties properties) {
            return configuration.containsKey(properties.getKey());
        }

        /**
         * Read a text.
         *
         * @param properties key to read
         * @return the value, or null
         */
        public String get(ServerProperties properties) {
            return configuration.getString(properties.getKey());
        }

        /**
         * Read a number.
         *
         * @param properties key to read
         * @return the value
         */
        public int getInt(ServerProperties properties) {
            return configuration.getInt(properties.getKey());
        }

        /** {@return the whole file, or null if it was not read} */
        public PropertiesConfiguration getConfiguration() {
            return configuration;
        }
    }

    /**
     * Find the internal field which contains the maximum number of players (from ChangeSlots by MrMicky, MIT License, see
     * THIRD_PARTY_NOTICES.md).
     *
     * @param playerList internal list of the players
     * @return the field
     * @throws ReflectiveOperationException if this version of Minecraft does not have the field
     */
    public static Field getMaxPlayersField(Object playerList) throws ReflectiveOperationException {
        Class<?> playerListClass = playerList.getClass().getSuperclass();

        try {
            Field field = playerListClass.getDeclaredField("maxPlayers");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            for (Field field : playerListClass.getDeclaredFields()) {
                if (field.getType() != int.class) {
                    continue;
                }

                field.setAccessible(true);

                if (field.getInt(playerList) == CoreSpigot.getInstance().getServer().getMaxPlayers()) {
                    return field;
                }
            }

            throw new NoSuchFieldException("Unable to find maxPlayers field in " + playerListClass.getName());
        }
    }

    /**
     * Save the current number of slots in the server.properties file
     * (from ChangeSlots by MrMicky, MIT License, see THIRD_PARTY_NOTICES.md).
     */
    public static void updateServerProperties() {
        java.util.Properties properties = new java.util.Properties();
        File propertiesFile = new File("server.properties");

        try {
            try (InputStream is = Files.newInputStream(propertiesFile.toPath())) {
                properties.load(is);
            }

            String maxPlayers = Integer.toString(CoreSpigot.getInstance().getServer().getMaxPlayers());

            if (properties.getProperty("max-players").equals(maxPlayers)) {
                return;
            }

            CoreSpigot.getInstance().getLogger().info("Saving max players to server.properties...");
            properties.setProperty("max-players", maxPlayers);

            try (OutputStream os = new FileOutputStream(propertiesFile)) {
                properties.store(os, "Minecraft server properties");
            }
        } catch (IOException e) {
            CoreSpigot.getInstance().getLogger().log(Level.WARNING, "Unable to save server.properties", e);
        }
    }
}

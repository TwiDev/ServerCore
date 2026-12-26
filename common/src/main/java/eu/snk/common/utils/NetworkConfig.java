/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

import eu.snk.api.lang.Lang;

/**
 * Values which depend on the environment and must not be written in the code.
 * They are read from the environment variables of the server.
 */
public final class NetworkConfig {
    /** Address of the internal web API, without slash at the end. */
    public static final String API_URL = getOrDefault("SNK_API_URL", "http://localhost:3015");

    /** Public address of the resource packs, without parameters. */
    public static final String RESOURCE_PACK_URL = getOrDefault("SNK_RESOURCE_PACK_URL", API_URL + "/texture");

    /** Language of the texts shown to the players, see {@link eu.snk.api.lang.Lang}. */
    public static final String LANGUAGE = getOrDefault("SNK_LANG", Lang.DEFAULT_LANGUAGE);

    /** Folder of the database credentials, with a slash at the end. */
    public static final String DATA_FOLDER = getOrDefault("SNK_DATA_FOLDER", "/home/data/");

    /** Public address of the main node, hidden to the staff behind the name of the node. */
    public static final String NODE_ADDRESS = getOrDefault("SNK_NODE_ADDRESS", "127.0.0.1");

    /** Secret key used by the online store to deliver the purchases, or null if the deliveries are disabled. */
    public static final String STORE_KEY = System.getenv("SNK_STORE_KEY");

    private NetworkConfig() {}

    private static String getOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);

        return value != null && !value.isEmpty() ? value : defaultValue;
    }
}

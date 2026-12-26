/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Kinds of servers. */
@Getter
@AllArgsConstructor
public enum SnkServerType {
    /** Login server. */
    AUTH("Auth", "Auth", true),
    /** First server of the players, where they choose what to do. */
    LOBBY("Lobby", "Lobby", true),
    /** Game world. */
    MAIN("Main", "World", true),
    /** Proxy or internal server, hidden from the lists. */
    PRIVATE("Private", null, true),
    /** Not declared. */
    UNKNOWN("Unknown", null, true),
    /** Proxy. */
    PROXY("Proxy", null, true),
    /** Server of the builders. */
    BUILD("Build", "build", false),
    /** Server of the developers. */
    DEV("Dev", "Dev", false),
    /** Temporary event. */
    EVENT("Event", null, true),
    /** Limbo where the players wait. */
    QUEUE("Queue", null, true);

    /** Name of this kind of server. */
    final String name;
    /** Name of the CloudNet task which starts these servers, or null. */
    final String taskName;
    /** If the server is open to everyone by default. */
    final boolean isPublic;

    /**
     * Find a kind of server.
     *
     * @param string name, in any case
     * @return the kind of server, or null
     */
    public static SnkServerType fromString(String string) {
        for (SnkServerType slyServer : values()) {
            if (string.equalsIgnoreCase(slyServer.getName())) return slyServer;
        }
        return null;
    }
}

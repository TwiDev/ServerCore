/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.limbo;

import java.util.UUID;

/** Message sent to a proxy to put a player in the limbo, a virtual server which costs nothing while he is waiting. */
public class LimboRequest {
    private String name;
    private UUID uuid;
    private LimboType limboType;
    private String fallbackServer;

    private LimboRequestPriority priority;

    /**
     * Create a request with a normal priority and without target server.
     *
     * @param name name of the player
     * @param uuid unique id of the player
     * @param limboType why the player is waiting
     */
    public LimboRequest(String name, UUID uuid, LimboType limboType) {
        this(name, uuid, limboType, null, LimboRequestPriority.NORMAL);
    }

    /**
     * Create a request with a normal priority.
     *
     * @param name name of the player
     * @param uuid unique id of the player
     * @param limboType why the player is waiting
     * @param fallbackServer server or group of servers that the player wants to join
     */
    public LimboRequest(String name, UUID uuid, LimboType limboType, String fallbackServer) {
        this(name, uuid, limboType, fallbackServer, LimboRequestPriority.NORMAL);
    }

    /**
     * Create a request without target server.
     *
     * @param name name of the player
     * @param uuid unique id of the player
     * @param limboType why the player is waiting
     * @param priority place in the queue
     */
    public LimboRequest(String name, UUID uuid, LimboType limboType, LimboRequestPriority priority) {
        this(name, uuid, limboType, null, priority);
    }

    /**
     * Create a request.
     *
     * @param name name of the player
     * @param uuid unique id of the player
     * @param limboType why the player is waiting
     * @param fallbackServer server or group of servers that the player wants to join, or null
     * @param priority place in the queue
     */
    public LimboRequest(String name, UUID uuid, LimboType limboType, String fallbackServer, LimboRequestPriority priority) {
        this.name = name;
        this.uuid = uuid;
        this.limboType = limboType;
        this.fallbackServer = fallbackServer;
        this.priority = priority;
    }

    /** {@return the place in the queue} */
    public LimboRequestPriority getPriority() {
        return priority;
    }

    /**
     * Change the place in the queue.
     *
     * @param priority new priority
     */
    public void setPriority(LimboRequestPriority priority) {
        this.priority = priority;
    }

    /** {@return the name of the player} */
    public String getName() {
        return name;
    }

    /**
     * Change the name of the player.
     *
     * @param name new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /** {@return the unique id of the player} */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Change the player.
     *
     * @param uuid unique id of the player
     */
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    /** {@return why the player is waiting} */
    public LimboType getLimboType() {
        return limboType;
    }

    /**
     * Change why the player is waiting.
     *
     * @param limboType new reason
     */
    public void setLimboType(LimboType limboType) {
        this.limboType = limboType;
    }

    /** {@return the server or group of servers that the player wants to join, or null} */
    public String getFallbackServer() {
        return fallbackServer;
    }

    /**
     * Change the server that the player wants to join.
     *
     * @param fallbackServer name of the server, or null
     */
    public void setFallbackServer(String fallbackServer) {
        this.fallbackServer = fallbackServer;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.redis;

/**
 * Names of the redis topics used by the servers to communicate.
 */
public final class RedisTopics {
    /** Ask the proxy to bring a moderator to the server of a player. */
    public static final String STP = "STP";

    /** Teleport a moderator to a player of the same server. */
    public static final String TP = "TP";

    /** Run a proxy command from a game server. */
    public static final String BUNGEE_COMMAND = "bungeeCommand";

    /** Send a player to a server. */
    public static final String CONNECT_TO_SERVER = "connectToServer";

    /** A player left: his data can be saved. */
    public static final String DISCONNECTED_PLAYERS = "disconnectedPlayers";

    /** Send a player back to the lobby. */
    public static final String HUB = "hub";

    /** Ask for the saved inventory of a player. */
    public static final String INVENTORY_REQUEST = "inventoryManagerRequest";

    /** Save the inventory of a player. */
    public static final String INVENTORY_SEND = "inventoryManagerSend";

    /** Put a player in a waiting queue. */
    public static final String LIMBO_REQUESTS = "limboRequests";

    /** Reload the MOTD of the proxies. */
    public static final String MOTD_UPDATE = "motdUpdate";

    /** Send a message to a player wherever he is. */
    public static final String NETWORK_MESSAGES = "networkMessagesComponent";

    /** Show a toast notification to a player wherever he is. */
    public static final String NETWORK_NOTIFICATIONS = "networkNotification";

    /** A player enabled or disabled his nickname. */
    public static final String NICK_UPDATE = "nickUpdate";

    /** A booster has been started on a server. */
    public static final String SERVER_BOOSTERS = "serverBoosters";

    /** A player wants to change his profile. */
    public static final String SWITCH_PLAYERS = "switchPlayers";

    private RedisTopics() {}
}

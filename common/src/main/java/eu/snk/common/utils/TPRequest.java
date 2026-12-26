/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

/** Message asking a game server to teleport a player to another one. */
public class TPRequest {
    /** Names of the teleported player, of the player to join and of the server. */
    public String authorName, targetName, server;

    /**
     * Create the message.
     *
     * @param authorName name of the teleported player
     * @param targetName name of the player to join
     * @param server name of the server where they are
     */
    public TPRequest(String authorName, String targetName, String server) {
        this.authorName = authorName;
        this.targetName = targetName;
        this.server = server;
    }

    /** {@return the name of the teleported player} */
    public String getAuthorName() {
        return authorName;
    }

    /** {@return the name of the player to join} */
    public String getTargetName() {
        return targetName;
    }

    /** {@return the name of the server where they are} */
    public String getServer() {
        return server;
    }
}

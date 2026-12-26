/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

/** Message asking the proxy to move a moderator to the server of a player. */
public class STPRequest {
    /** Names of the moderator and of the player. */
    public String authorName, targetName;

    /**
     * Create the message.
     *
     * @param authorName name of the moderator
     * @param targetName name of the player
     */
    public STPRequest(String authorName, String targetName) {
        this.authorName = authorName;
        this.targetName = targetName;
    }

    /** {@return the name of the moderator} */
    public String getAuthorName() {
        return authorName;
    }

    /** {@return the name of the player} */
    public String getTargetName() {
        return targetName;
    }
}

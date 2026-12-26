/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.sync;

import java.util.UUID;

/** Message asking for the inventory of a game profile. The proxy of the inventories answers with an {@link InventorySendMessage}. */
public class InventoryRequestMessage {
    private final UUID requester;
    private final UUID profile;
    private final String requesterName;
    private final int requestType;

    /**
     * Create the message.
     *
     * @param requester unique id of the player
     * @param profile id of the game profile
     * @param requesterName name of the player
     * @param requestType type of request
     */
    public InventoryRequestMessage(UUID requester, UUID profile, String requesterName, int requestType) {
        this.requester = requester;
        this.profile = profile;
        this.requesterName = requesterName;
        this.requestType = requestType;
    }

    /** {@return the id of the game profile} */
    public UUID getProfile() {
        return this.profile;
    }

    /** {@return the unique id of the player} */
    public UUID getRequester() {
        return this.requester;
    }

    /** {@return the name of the player} */
    public String getRequesterName() {
        return this.requesterName;
    }

    /** {@return the type of request} */
    public int getRequestType() {
        return this.requestType;
    }
}

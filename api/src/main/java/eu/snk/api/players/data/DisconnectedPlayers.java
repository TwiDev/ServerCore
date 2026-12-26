/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.data;

import java.util.UUID;

/** Message sent to the proxies when the data of a player can be saved. */
public class DisconnectedPlayers {
    private final UUID uuid;
    private final UUID profile;

    /**
     * Create the message.
     *
     * @param uuid unique id of the player
     * @param profile id of the game profile used by the player, or null
     */
    public DisconnectedPlayers(UUID uuid, UUID profile) {
        this.uuid = uuid;
        this.profile = profile;
    }

    /** {@return the unique id of the player} */
    public UUID getUuid() {
        return uuid;
    }

    /** {@return the id of the game profile, or null} */
    public UUID getProfile() {
        return profile;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.servers;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** List of players on a server. */
public class ServerPlayers {
    /** Unique ids of the players. */
    @Getter @Setter private List<UUID> players = new ArrayList<>();

    /**
     * Add a player.
     *
     * @param uuid unique id of the player
     */
    public void add(UUID uuid) {
        players.add(uuid);
    }

    /**
     * Remove a player.
     *
     * @param uuid unique id of the player
     */
    public void remove(UUID uuid) {
        players.remove(uuid);
    }
}

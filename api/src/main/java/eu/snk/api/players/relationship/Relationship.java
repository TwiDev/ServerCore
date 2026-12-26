/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.relationship;

import java.util.UUID;

/** Friendship or friend request between two players. */
public class Relationship {
    private long id;
    private UUID player1Uuid, player2Uuid;
    private String player1Name, player2Name;
    private int type;

    /**
     * Create a relationship.
     *
     * @param id identifier
     * @param player1Uuid unique id of the player who sent the request
     * @param player2Uuid unique id of the player who received it
     * @param player1Name name of the player who sent the request
     * @param player2Name name of the player who received it
     * @param type 1 for friends, 0 for a request
     */
    public Relationship(long id, UUID player1Uuid, UUID player2Uuid, String player1Name, String player2Name, int type) {
        this.id = id;
        this.player1Uuid = player1Uuid;
        this.player2Uuid = player2Uuid;
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.type = type;
    }

    /** {@return the identifier} */
    public long getId() {
        return id;
    }

    /** {@return the unique id of the player who sent the request} */
    public UUID getPlayer1Uuid() {
        return player1Uuid;
    }

    /** {@return the unique id of the player who received the request} */
    public UUID getPlayer2Uuid() {
        return player2Uuid;
    }

    /** {@return the name of the player who sent the request} */
    public String getPlayer1Name() {
        return player1Name;
    }

    /** {@return the name of the player who received the request} */
    public String getPlayer2Name() {
        return player2Name;
    }

    /** {@return 1 for friends, 0 for a request} */
    public int getType() {
        return type;
    }

    /**
     * Change the identifier.
     *
     * @param id new identifier
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Change the player who sent the request.
     *
     * @param player1Uuid unique id of the player
     */
    public void setPlayer1Uuid(UUID player1Uuid) {
        this.player1Uuid = player1Uuid;
    }

    /**
     * Change the player who received the request.
     *
     * @param player2Uuid unique id of the player
     */
    public void setPlayer2Uuid(UUID player2Uuid) {
        this.player2Uuid = player2Uuid;
    }

    /**
     * Change the name of the player who sent the request.
     *
     * @param player1Name new name
     */
    public void setPlayer1Name(String player1Name) {
        this.player1Name = player1Name;
    }

    /**
     * Change the name of the player who received the request.
     *
     * @param player2Name new name
     */
    public void setPlayer2Name(String player2Name) {
        this.player2Name = player2Name;
    }

    /**
     * Change the type.
     *
     * @param type 1 for friends, 0 for a request
     */
    public void setType(int type) {
        this.type = type;
    }
}

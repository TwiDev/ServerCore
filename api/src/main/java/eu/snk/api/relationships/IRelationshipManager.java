/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.relationships;

import eu.snk.api.Callback;
import eu.snk.api.players.relationship.Relationship;

import java.util.List;
import java.util.UUID;

/** Gives access to the friends and the friend requests. */
public interface IRelationshipManager {
    /**
     * Read the relationships of a player, on another thread.
     *
     * @param memberUUID unique id of the player
     * @param callback receives the relationships
     * @param limit maximum number of relationships
     * @param offset number of relationships to skip
     */
    void getRelationship(UUID memberUUID, Callback<List<IRelationshipModel>> callback, int limit, int offset);

    /**
     * Find the relationship between two players.
     *
     * @param greater unique id of the first player
     * @param lower unique id of the second player
     * @return the relationship, or null
     */
    IRelationshipModel getRelationship(UUID greater, UUID lower);

    /**
     * Find a relationship.
     *
     * @param id identifier
     * @return the relationship, or null
     */
    IRelationshipModel getRelationship(int id);

    /**
     * Save a relationship.
     *
     * @param relationship relationship to save
     * @return the saved relationship, or null
     */
    IRelationshipModel createRelationShip(Relationship relationship);
}

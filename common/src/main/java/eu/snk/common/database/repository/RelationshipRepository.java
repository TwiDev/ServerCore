/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.repository;

import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.common.database.Database;
import eu.snk.common.database.model.RelationshipTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Requests about the friends and the friend requests.
 */
public class RelationshipRepository {
    /**
     * {@return the relationship, if it still exists}
     *
     * @param id identifier of the relationship
     */
    public Optional<RelationshipTemplate> find(int id) {
        return relationships().find(id);
    }

    /**
     * Find the request sent by a player to another one.
     *
     * @param sender unique id of the player who sent the request
     * @param receiver unique id of the player who received it
     * @return the request, accepted or not
     */
    public Optional<RelationshipTemplate> findRequest(UUID sender, UUID receiver) {
        return relationships().findFirst("WHERE member_id_1 = ? AND member_id_2 = ?", sender, receiver);
    }

    /**
     * Find the relationship between two players, whoever sent the request.
     *
     * @param first unique id of a player
     * @param second unique id of the other player
     * @return the relationship
     */
    public Optional<RelationshipTemplate> findBetween(UUID first, UUID second) {
        return relationships().findFirst(
                "WHERE (member_id_1 = ? AND member_id_2 = ?) OR (member_id_1 = ? AND member_id_2 = ?)", first, second, second, first);
    }

    /**
     * {@return his friends, and the requests sent or received}
     *
     * @param member unique id of the player
     */
    public List<RelationshipTemplate> findByMember(UUID member) {
        return relationships().findAll("WHERE member_id_1 = ? OR member_id_2 = ?", member, member);
    }

    /**
     * Find the request sent by a player to another one, or create it.
     *
     * @param sender player who sends the request
     * @param receiver player who receives it
     * @return the existing or created request
     */
    public RelationshipTemplate findOrCreate(SnkOfflinePlayer sender, SnkOfflinePlayer receiver) {
        return findRequest(sender.getUUID(), receiver.getUUID()).orElseGet(() -> {
            Map<SQLPlaceHolders, Object> values = new HashMap<>();
            values.put(RelationshipTemplate.PlaceHolder.MEMBER_UUID_1, sender.getUUID().toString());
            values.put(RelationshipTemplate.PlaceHolder.MEMBER_UUID_2, receiver.getUUID().toString());
            values.put(RelationshipTemplate.PlaceHolder.MEMBER_NAME_1, sender.getName());
            values.put(RelationshipTemplate.PlaceHolder.MEMBER_NAME_2, receiver.getName());

            return Database.table(RelationshipTemplate.class, new SQLPlaceHolder(values)).insert();
        });
    }

    /**
     * Remove a friend, or refuse a request.
     *
     * @param id identifier of the relationship
     */
    public void delete(int id) {
        relationships().delete(id);
    }

    private static SQLManager<RelationshipTemplate, Integer> relationships() {
        return Database.table(RelationshipTemplate.class);
    }
}

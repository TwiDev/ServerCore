/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import lombok.Getter;

/**
 * Table {@code members_relationships}: friendship or friend request between two players.
 */
@Getter
public class RelationshipTemplate extends SQLTemplate {
    /** Type of a request which is not accepted yet. */
    public static final int PENDING = 0;

    /** Type of an accepted request. */
    public static final int FRIENDS = 1;

    /** Unique id of the player who sent the request. */
    @SQLColumn(columnName = "member_id_1") private SQLValue<String> primaryMember = new SQLValue<>(PlaceHolder.MEMBER_UUID_1);

    /** Unique id of the player who received the request. */
    @SQLColumn(columnName = "member_id_2") private SQLValue<String> secondaryMember = new SQLValue<>(PlaceHolder.MEMBER_UUID_2);

    /** Name of the player who sent the request. */
    @SQLColumn(columnName = "member_name_1") private SQLValue<String> primaryMemberName = new SQLValue<>(PlaceHolder.MEMBER_NAME_1);

    /** Name of the player who received the request. */
    @SQLColumn(columnName = "member_name_2") private SQLValue<String> secondaryMemberName = new SQLValue<>(PlaceHolder.MEMBER_NAME_2);

    /** {@link #PENDING} or {@link #FRIENDS}. */
    @SQLColumn(columnName = "relationship_type") private int type = PENDING;

    /**
     * Create a row with the default values.
     */
    public RelationshipTemplate() {
        super("relationship_id", "members_relationships");
    }

    /** {@return the identifier of the relationship} */
    public int getId() {
        return ((Number) getPrimaryValue()).intValue();
    }

    /** {@return if the request was accepted} */
    public boolean isAccepted() {
        return type == FRIENDS;
    }

    /**
     * Turn the request into a friendship.
     */
    public void accept() {
        this.set("relationship_type", FRIENDS);
    }

    /**
     * Values given when a request is sent.
     */
    public enum PlaceHolder implements SQLPlaceHolders {
        /** Unique id of the player who sends the request. */
        MEMBER_UUID_1,
        /** Unique id of the player who receives the request. */
        MEMBER_UUID_2,
        /** Name of the player who sends the request. */
        MEMBER_NAME_1,
        /** Name of the player who receives the request. */
        MEMBER_NAME_2
    }
}

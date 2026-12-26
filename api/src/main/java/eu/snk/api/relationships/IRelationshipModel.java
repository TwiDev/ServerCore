/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.relationships;

import java.util.UUID;

/** Relationship saved in the database. */
public interface IRelationshipModel {
    /** {@return the identifier} */
    int getId();

    /** {@return 1 for friends, 0 for a request} */
    long getType();

    /** {@return the name of the first player} */
    String getGreaterMemberName();

    /** {@return the name of the second player} */
    String getLowerMemberName();

    /** {@return the unique id of the first player} */
    UUID getGreaterMemberUUID();

    /** {@return the unique id of the second player} */
    UUID getLowerMemberUUID();

    /** {@return if the relationship is in the database} */
    boolean isExists();

    /** Delete the relationship. */
    void destroy();

    /** Save the changes. */
    void save();
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import eu.snk.api.manager.sql.templates.SQLTemplate;
import lombok.Getter;

/**
 * Table {@code member_nameable}: nickname used by a player to hide his identity.
 */
@Getter
public class NameablePlayerTemplate extends SQLTemplate {
    /** Nickname, {@code none} if the player did not choose one. */
    @SQLColumn(columnName = "member_nickname") private String nickname = "none";

    /** Texture and signature of the skin, {@code none} without skin. */
    @SQLColumn(columnName = "member_skin") private String skin = "none";

    /** Power of the rank displayed with the nickname. */
    @SQLColumn(columnName = "member_power") private long power = 0;

    /** Nicknames used before. */
    @SQLColumn(columnName = "member_nickname_history") private String nicknameHistory = "none";

    /**
     * Create a row with the default values.
     */
    public NameablePlayerTemplate() {
        super("member_uuid", "member_nameable");
    }
}

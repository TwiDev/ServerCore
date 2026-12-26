/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.manager.sql.templates.models.DefaultsHolders;
import lombok.Getter;

/**
 * Table {@code moderator}: state of a moderator.
 */
@Getter
public class ModeratorTemplate extends SQLTemplate {
    /** Unique id of the player. */
    @SQLColumn(columnName = "moderator_uuid", primaryColumn = true)
    private SQLValue<String> uuid = new SQLValue<>(DefaultsHolders.PLAYER_UUID);

    /** If the moderation mode is enabled, as text. */
    @SQLColumn(columnName = "moderator_mod") private String mod = Boolean.toString(false);

    /** If the moderator is invisible, as text. */
    @SQLColumn(columnName = "moderator_vanish") private String vanish = Boolean.toString(false);

    /** Name of the watched player, {@code none} without target. */
    @SQLColumn(columnName = "moderator_cible") private String cible = "none";

    /**
     * Create a row with the default values.
     */
    public ModeratorTemplate() {
        super("moderator_uuid", "moderator");
    }
}

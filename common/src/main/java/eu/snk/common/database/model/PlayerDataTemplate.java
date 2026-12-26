/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import com.google.gson.Gson;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.utils.JsonMap;
import eu.snk.common.players.data.QuestData;
import java.util.ArrayList;
import java.util.Collections;
import lombok.Getter;

/**
 * Table {@code members_data}: progress of one game profile. The key is the id of the profile, not of the player.
 */
@Getter
public class PlayerDataTemplate extends SQLTemplate {
    /** Areas already discovered, as a JSON list. */
    @SQLColumn(columnName = "member_areas") private String areas = new Gson().toJson(new ArrayList<>());

    /** Recipes already unlocked, as a JSON list. */
    @SQLColumn(columnName = "member_recipes") private String recipes = new Gson().toJson(new ArrayList<>());

    /** State of the quests. */
    @SQLColumn(columnName = "member_quests_data", isMap = true)
    private String questsData = new Gson().toJson(new JsonMap<>(Collections.singletonMap(QuestData.DEFAULT_KEY.getName(), "salut")));

    /**
     * Create a row with the default values.
     */
    public PlayerDataTemplate() {
        super("member_uuid", "members_data");
    }
}

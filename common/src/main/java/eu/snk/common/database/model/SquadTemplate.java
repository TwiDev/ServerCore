/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import com.google.gson.Gson;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.manager.sql.templates.models.DefaultsHolders;
import eu.snk.api.squad.SquadData;
import eu.snk.api.squad.SquadHouse;
import eu.snk.api.squad.parameters.SquadParameters;
import eu.snk.api.utils.JsonMap;
import eu.snk.common.squad.SnkSquadRequests;
import eu.snk.common.utils.JsonList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import lombok.Getter;

/**
 * Table {@code members_squad}: one row for each squad.
 */
@Getter
public class SquadTemplate extends SQLTemplate {
    /** Unique name of the squad. */
    @SQLColumn(columnName = "squad_name", primaryColumn = true) private SQLValue<String> name = new SQLValue<>(DefaultsHolders.SQUAD_NAME);

    /** Members and their rank, as JSON. See {@link SquadData}. */
    @SQLColumn(columnName = "squad_data") private String data = new Gson().toJson(new SquadData());

    /** House of the squad, as JSON. See {@link SquadHouse}. */
    @SQLColumn(columnName = "squad_house") private String house = new Gson().toJson(new SquadHouse());

    /** Permissions of each rank, as JSON, {@code empty} until the first load. */
    @SQLColumn(columnName = "squad_perms") private String perms = "empty";

    /** Money of the bank. */
    @SQLColumn(columnName = "squad_solde") private long solde = 0;

    /** Value of each {@link SquadParameters}, as JSON. */
    @SQLColumn(columnName = "squad_parameters") private String parameters = createParameters();

    /** Level. */
    @SQLColumn(columnName = "squad_level") private long level = 1;

    /** Experience. */
    @SQLColumn(columnName = "squad_xp") private long xp = 0;

    /** Progress of the current achievements, as JSON. */
    @SQLColumn(columnName = "squad_current_achievements")
    private String currentAchievements = new Gson().toJson(new JsonMap<>(Collections.emptyMap()));

    /** Completed achievements, as a JSON list. */
    @SQLColumn(columnName = "squad_completed_achievements")
    private String completedAchievements = new Gson().toJson(new JsonList<>(new ArrayList<>()));

    /** Pending requests to join the squad, as JSON. */
    @SQLColumn(columnName = "squad_requests") private String requests = new SnkSquadRequests().toJson();

    /** Description, {@code none} without description. */
    @SQLColumn(columnName = "squad_description") private String description = "none";

    /**
     * Create a row with the default values.
     */
    public SquadTemplate() {
        super("squad_id", "members_squad");
    }

    private static String createParameters() {
        Map<String, Object> parameters = new HashMap<>();
        for (SquadParameters parameter : SquadParameters.values()) {
            parameters.put(parameter.toString(), parameter.getDefaultValue());
        }

        return new Gson().toJson(new JsonMap<>(parameters));
    }
}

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
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.api.utils.JsonMap;
import eu.snk.common.players.ProfileData;
import eu.snk.common.squad.SnkSquadRequests;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;

/**
 * Table {@code members}: one row for each player, with the data shared by all his game profiles.
 */
@Getter
public class PlayerTemplate extends SQLTemplate {
    /** Unique id of the player. */
    @SQLColumn(columnName = "member_uuid", primaryColumn = true)
    private SQLValue<String> uuid = new SQLValue<>(DefaultsHolders.PLAYER_UUID);

    /** Last known name. */
    @SQLColumn(columnName = "member_name") private SQLValue<String> name = new SQLValue<>(DefaultsHolders.PLAYER_NAME);

    /** Power of the rank, see {@link eu.snk.api.rank.RankList}. */
    @SQLColumn(columnName = "member_power") private long power = 0;

    /** Timestamp when the rank expires, 0 if it never expires. */
    @SQLColumn(columnName = "member_power_reset") private long powerReset = 0;

    /** Name of the squad, {@code none} without squad. */
    @SQLColumn(columnName = "member_scad") private String scad = "none";

    /** Requests to join a squad, as JSON. */
    @SQLColumn(columnName = "member_scad_closed") private String scadRequest = new SnkSquadRequests().toJson();

    /** Game profiles of the player, as JSON. See {@link ProfileData}. */
    @SQLColumn(columnName = "member_profiles") private String profiles = createProfiles();

    /** Value of each {@link SnkPlayerSettings}. */
    @SQLColumn(columnName = "member_settings", isMap = true) private String settings = createSettings();

    /** Items bought in the store. */
    @SQLColumn(columnName = "member_store_data", isMap = true)
    private String storeData = new Gson().toJson(new JsonMap<>(Collections.emptyMap()));

    /** 1 if the player uses his nickname, 0 otherwise. */
    @SQLColumn(columnName = "member_nickname_activate") private long nicknameActivated = 0;

    /**
     * Create a row with the default values.
     */
    public PlayerTemplate() {
        super("member_uuid", "members");
    }

    private static String createProfiles() {
        return new Gson().toJson(new ProfileData().add(new ProfileData.Profile(UUID.randomUUID(), "Profil #1")));
    }

    private static String createSettings() {
        Map<String, Object> settings = new HashMap<>();
        for (SnkPlayerSettings setting : SnkPlayerSettings.values()) {
            settings.put(setting.toString(), setting.getDefaultValue());
        }

        return new Gson().toJson(new JsonMap<>(settings));
    }
}

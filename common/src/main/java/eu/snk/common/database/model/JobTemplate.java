/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import com.google.gson.Gson;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.players.data.Jobs;
import eu.snk.api.utils.JsonMap;
import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;

/**
 * Table {@code members_job}: jobs of one game profile. The key is the id of the profile, not of the player.
 */
@Getter
public class JobTemplate extends SQLTemplate {
    /** Level of each job, as JSON. */
    @SQLColumn(columnName = "job_levels") private String levels = forEachJob(0L);

    /** Experience of the miner job. */
    @SQLColumn(columnName = "job_miner") private long miner = 0;

    /** Experience of the hunter job. */
    @SQLColumn(columnName = "job_hunter") private long hunter = 0;

    /** Experience of the fisher job. */
    @SQLColumn(columnName = "job_fisher") private long fisher = 0;

    /** Experience of the soldier job. */
    @SQLColumn(columnName = "job_soldier") private long soldier = 0;

    /** Experience of the farmer job. */
    @SQLColumn(columnName = "job_farmer") private long farmer = 0;

    /** Experience of the lumberjack job. */
    @SQLColumn(columnName = "job_lumberjack") private long lumberjack = 0;

    /** Rewards already claimed for each job, as JSON. Each value is a bit set: one bit for each level. */
    @SQLColumn(columnName = "job_data") private String data = forEachJob("0");

    /**
     * Create a row with the default values.
     */
    public JobTemplate() {
        super("member_uuid", "members_job");
    }

    private static String forEachJob(Object value) {
        Map<Jobs, Object> values = new EnumMap<>(Jobs.class);
        for (Jobs job : Jobs.values()) {
            values.put(job, value);
        }

        return new Gson().toJson(new JsonMap<>(values));
    }
}

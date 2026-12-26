/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players.data;

import eu.snk.api.players.data.jobs.JobData;
import eu.snk.api.players.data.jobs.JobReward;
import eu.snk.api.players.data.jobs.JobTools;

import java.util.ArrayList;
import java.util.List;

/** Progress of a player in a job. */
public class CJobData implements JobData {
    final List<CJobReward> rewards;
    final CJobTools tool;

    /**
     * Create the progress.
     *
     * @param tool level and experience
     * @param rewards rewards of the job
     */
    public CJobData(CJobTools tool, List<CJobReward> rewards) {
        this.tool = tool;
        this.rewards = rewards;
    }

    @Override
    public List<JobReward> getRewards() {
        return new ArrayList<>(rewards);
    }

    @Override
    public JobTools getTools() {
        return tool;
    }
}

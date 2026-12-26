/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.data.jobs;

import java.util.List;

/** Progress of a player in a job. */
public interface JobData {
    /** {@return the rewards of the job} */
    List<JobReward> getRewards();

    /** {@return the level and the experience} */
    JobTools getTools();
}

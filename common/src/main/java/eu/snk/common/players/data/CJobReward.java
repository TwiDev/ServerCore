/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players.data;

import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.data.jobs.JobReward;

/** Reward given when a level of a job is reached. */
public class CJobReward implements JobReward {
    final String name;
    final Object object;
    final int level;

    /**
     * Create a reward.
     *
     * @param name name of the reward
     * @param object content of the reward
     * @param level level needed to receive it
     */
    public CJobReward(String name, Object object, int level) {
        this.name = name;
        this.object = object;
        this.level = level;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Object getObject() {
        return object;
    }

    @Override
    public int getLevel() {
        return level;
    }

    @Override
    public void reward(SnkPlayer snkPlayer) {}
}

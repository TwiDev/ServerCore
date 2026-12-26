/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.data.jobs;

import eu.snk.api.players.SnkPlayer;

/** Reward given when a level of a job is reached. */
public interface JobReward {
    /** {@return the name of the reward} */
    String getName();

    /** {@return the content of the reward} */
    Object getObject();

    /** {@return the level needed to receive it} */
    int getLevel();

    /**
     * Give the reward.
     *
     * @param player player who receives it
     */
    void reward(SnkPlayer player);
}

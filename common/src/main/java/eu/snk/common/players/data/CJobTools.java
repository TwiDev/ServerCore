/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players.data;

import eu.snk.api.players.data.jobs.JobTools;

/** Level and experience of a job. */
public class CJobTools implements JobTools {
    final int level, progression;

    /**
     * Create the values.
     *
     * @param level level
     * @param progression experience
     */
    public CJobTools(int level, int progression) {
        this.level = level;
        this.progression = progression;
    }

    @Override
    public int getLevel() {
        return level;
    }

    @Override
    public int getProgression() {
        return progression;
    }
}

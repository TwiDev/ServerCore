/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.data.jobs;

/** Level and experience of a job. */
public interface JobTools {
    /** {@return the level} */
    int getLevel();

    /** {@return the experience} */
    int getProgression();
}

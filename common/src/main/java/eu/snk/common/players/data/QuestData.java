/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players.data;

import eu.snk.api.players.data.quests.QuestsDataKey;

/**
 * Keys of the quests declared by this project.
 */
public enum QuestData implements QuestsDataKey {
    /** Quest of the new profiles. */
    DEFAULT_KEY("defaultQuest", false),
    /** Quest used by the tests. */
    TEST("test", false);

    private final String name;

    private final boolean temp;

    QuestData(String name, boolean temp) {
        this.name = name;
        this.temp = temp;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isTemp() {
        return temp;
    }
}

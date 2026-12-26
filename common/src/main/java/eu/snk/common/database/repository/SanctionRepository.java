/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.repository;

import eu.snk.api.moderators.Sanction;
import eu.snk.common.database.Database;

import java.util.List;
import java.util.UUID;

/**
 * Requests about the sanctions. They are created by {@link eu.snk.api.players.SnkOfflinePlayer}.
 */
public class SanctionRepository {
    /**
     * {@return every sanction received by the player, the most recent first}
     *
     * @param target unique id of the player
     */
    public List<Sanction.SanctionModel> findByTarget(UUID target) {
        return Database.table(Sanction.SanctionModel.class).findAll("WHERE targetID = ? ORDER BY sanctionTS DESC", target);
    }
}

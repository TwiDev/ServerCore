/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.model;

import eu.snk.api.manager.sql.templates.SQLTemplate;
import lombok.Getter;

/**
 * Table {@code members_wallet}: money of a player.
 */
@Getter
public class WalletTemplate extends SQLTemplate {
    /** Money bought in the store (Titan Coins). */
    @SQLColumn(columnName = "member_solde") private long solde = 0;

    /** Money earned in game. */
    @SQLColumn(columnName = "member_coins") private long coins = 100;

    /**
     * Create a row with the default values.
     */
    public WalletTemplate() {
        super("member_uuid", "members_wallet");
    }
}

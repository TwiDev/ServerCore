/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.form;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Form which can be shown to the Bedrock players.
 *
 * @param <T> type of the Cumulus builder
 */
public interface BedrockBuilder<T> {
    /**
     * Add the elements of the form.
     *
     * @param t builder of the form
     */
    void buildForm(T t);

    /**
     * Show the form to a player. Does nothing by default.
     *
     * @param plugin plugin which opens the form
     * @param player Bedrock player
     */
    default void openForm(JavaPlugin plugin, Player player) {}
}

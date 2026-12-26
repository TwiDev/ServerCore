/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.callback;

import org.geysermc.cumulus.component.ButtonComponent;
import org.geysermc.cumulus.response.CustomFormResponse;

/** Receives the answer of a Bedrock player to a form. Each method is optional. */
public interface UICallback {
    /**
     * Called when the player clicks on a button.
     *
     * @param button clicked button
     */
    default void onButtonClick(ButtonComponent button) {}

    /**
     * Called when the player clicks on a button.
     *
     * @param button position of the button, from 0
     */
    default void onButtonClick(int button) {}

    /**
     * Called when the player answers a form with several elements.
     *
     * @param response answers of the player
     * @return true if the answer was handled
     */
    default boolean onButtonClick(CustomFormResponse response) {
        return false;
    }
}

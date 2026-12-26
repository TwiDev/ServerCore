/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements.components;

import eu.snk.api.ui.bedrock.elements.UIElementType;
import eu.snk.api.ui.bedrock.handler.UIComponent;

/** Switch in a form. */
public class ToggleComponent extends UIComponent {
    private boolean isToggle = false;

    /**
     * Create a switch.
     *
     * @param name text displayed next to the switch
     */
    public ToggleComponent(String name) {
        super(name, UIElementType.TOGGLE);
    }

    /** {@return if the switch is on at first} */
    public boolean isToggle() {
        return isToggle;
    }

    /**
     * Turn the switch on or off.
     *
     * @param toggle true for on
     * @return this object
     */
    public ToggleComponent setToggle(boolean toggle) {
        isToggle = toggle;

        return this;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements.components;

import eu.snk.api.ui.bedrock.elements.UIElementType;
import eu.snk.api.ui.bedrock.handler.UIComponent;

/** List of choices in a form. */
public class DropDownComponent extends UIComponent {
    String[] options = {};

    /**
     * Create an empty list.
     *
     * @param name text displayed next to the list
     */
    public DropDownComponent(String name) {
        super(name, UIElementType.DROPDOWN);
    }

    /** {@return the choices} */
    public String[] getOptions() {
        return options;
    }

    /**
     * Change the choices.
     *
     * @param options new choices
     * @return this object
     */
    public DropDownComponent setOptions(String... options) {
        this.options = options;

        return this;
    }
}

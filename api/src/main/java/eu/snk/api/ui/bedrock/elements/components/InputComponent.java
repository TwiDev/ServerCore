/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements.components;

import eu.snk.api.ui.bedrock.elements.UIElementType;
import eu.snk.api.ui.bedrock.handler.UIComponent;

/** Text field in a form. */
public class InputComponent extends UIComponent {
    String placeholder = "", defaultText = "";

    /**
     * Create a text field.
     *
     * @param name text displayed next to the field
     */
    public InputComponent(String name) {
        super(name, UIElementType.INPUT);
    }

    /** {@return the example displayed while the field is empty} */
    public String getPlaceholder() {
        return placeholder;
    }

    /** {@return the text already written in the field} */
    public String getDefaultText() {
        return defaultText;
    }

    /**
     * Write a text in the field.
     *
     * @param defaultText new text
     * @return this object
     */
    public InputComponent setDefaultText(String defaultText) {
        this.defaultText = defaultText;

        return this;
    }

    /**
     * Show an example while the field is empty.
     *
     * @param placeholder new example
     * @return this object
     */
    public InputComponent setPlaceholder(String placeholder) {
        this.placeholder = placeholder;

        return this;
    }
}

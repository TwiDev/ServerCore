/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.handler;

import eu.snk.api.ui.bedrock.elements.UIElementType;

/** Element of a form. */
public abstract class UIComponent {
    final String name;
    final UIElementType uiElementType;

    /**
     * Create an element.
     *
     * @param name text of the element
     * @param uiElementType kind of element
     */
    public UIComponent(String name, UIElementType uiElementType) {
        this.name = name;
        this.uiElementType = uiElementType;
    }

    /** {@return the text of the element} */
    public String getName() {
        return name;
    }

    /** {@return the kind of element} */
    public UIElementType getUiElementType() {
        return uiElementType;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements.components;

import eu.snk.api.ui.bedrock.elements.UIElementType;
import eu.snk.api.ui.bedrock.handler.UIComponent;
import org.geysermc.cumulus.util.FormImage;

/** Button in a form, with an optional picture. */
public class SimpleButtonComponent extends UIComponent {
    String imageUrl = null;

    /**
     * Create a button.
     *
     * @param name text of the button
     */
    public SimpleButtonComponent(String name) {
        super(name, UIElementType.BUTTON);
    }

    /** {@return the address of the picture, or null} */
    public String getImageUrl() {
        return imageUrl;
    }

    /** {@return the picture for the form, or null} */
    public FormImage getFormImage() {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            return FormImage.of(FormImage.Type.URL, imageUrl);
        }

        return null;
    }

    /**
     * Add a picture.
     *
     * @param imageUrl address of the picture
     * @return this object
     */
    public SimpleButtonComponent setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;

        return this;
    }
}

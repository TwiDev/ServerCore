/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements;

/** Kinds of elements in a form. */
public enum UIElementType {

    /** List of choices. */
    DROPDOWN,
    /** Text field. */
    INPUT,
    /** Switch. */
    TOGGLE,
    /** Number between two limits. */
    SLIDER,
    /** Button. */
    @Deprecated BUTTON

}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.callback.response;

/**
 * Answer to one element of a form. Replaced by {@link eu.snk.api.ui.bedrock.callback.UICallback}.
 *
 * @param <T> class of the element
 */
@Deprecated
public class UIElementResult<T> {
    Class<T> element;

    /**
     * Create an answer.
     *
     * @param element class of the element
     */
    public UIElementResult(Class<T> element) {
        this.element = element;
    }
}

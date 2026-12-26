/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements;

/**
 * Creates an element of a form step by step.
 *
 * @param <T> class of the element
 */
public class UIElement<T> {
    final Class<T> baseComponent;

    private String name = "A another element";

    /**
     * Start with an empty element.
     *
     * @param baseComponent class of the element, with a constructor which takes its name
     */
    public UIElement(Class<T> baseComponent) {
        this.baseComponent = baseComponent;
    }

    /**
     * Create the element.
     *
     * @return the element, whose options can be changed
     */
    public T builder() {
        try {
            return baseComponent.getConstructor(String.class).newInstance(name);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to create a " + baseComponent.getSimpleName(), e);
        }
    }

    /**
     * Change the name.
     *
     * @param name text displayed next to the element
     * @return this object
     */
    public UIElement<T> setName(String name) {
        this.name = name;

        return this;
    }

    /** {@return the text displayed next to the element} */
    public String getName() {
        return name;
    }
}

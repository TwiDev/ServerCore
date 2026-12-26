/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.elements.components;

import eu.snk.api.ui.bedrock.elements.UIElementType;
import eu.snk.api.ui.bedrock.handler.UIComponent;
import org.checkerframework.checker.index.qual.Positive;

/** Number to choose between two limits in a form. */
public class SliderComponent extends UIComponent {
    float max = 10, min = 0, base = 5;

    @Positive int interval = 1;

    /**
     * Create a slider.
     *
     * @param name text displayed next to the slider
     */
    public SliderComponent(String name) {
        super(name, UIElementType.SLIDER);
    }

    /**
     * Change the highest value.
     *
     * @param max new value
     * @return this object
     */
    public SliderComponent setMax(int max) {
        this.max = max;

        return this;
    }

    /**
     * Change the lowest value.
     *
     * @param min new value
     * @return this object
     */
    public SliderComponent setMin(int min) {
        this.min = min;

        return this;
    }

    /**
     * Change the difference between two values.
     *
     * @param interval new difference
     * @return this object
     */
    public SliderComponent setInterval(int interval) {
        this.interval = interval;

        return this;
    }

    /**
     * Change the value selected at first.
     *
     * @param base new value
     * @return this object
     */
    public SliderComponent setBase(int base) {
        this.base = base;

        return this;
    }

    /** {@return the highest value} */
    public float getMax() {
        return max;
    }

    /** {@return the lowest value} */
    public float getMin() {
        return min;
    }

    /** {@return the value selected at first} */
    public float getBase() {
        return base;
    }

    /** {@return the difference between two values} */
    public int getInterval() {
        return interval;
    }
}

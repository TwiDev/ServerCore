/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Map saved as JSON in a text column.
 *
 * <p>The name of the field is part of the saved data ({@code {"m": {...}}}): it must not change.
 *
 * @param <E> type of the keys
 * @param <T> type of the values
 */
public class JsonMap<E, T> {
    private final HashMap<E, T> m;

    /**
     * Copy a map.
     *
     * @param map entries to copy
     */
    public JsonMap(Map<? extends E, ? extends T> map) {
        this.m = new HashMap<>(map);
    }

    /** {@return the entries, which can be modified} */
    public HashMap<E, T> getHashMap() {
        return m;
    }
}

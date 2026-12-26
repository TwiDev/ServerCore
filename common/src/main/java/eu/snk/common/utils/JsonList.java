/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

import java.util.List;

/**
 * List saved as JSON in a text column.
 *
 * <p>The name of the field is part of the saved data: it must not change.
 *
 * @param <E> type of the elements
 */
public class JsonList<E> {
    final List<E> l;

    /**
     * Use a list.
     *
     * @param l elements
     */
    public JsonList(List<E> l) {
        this.l = l;
    }

    /** {@return the elements} */
    public List<E> getList() {
        return l;
    }
}

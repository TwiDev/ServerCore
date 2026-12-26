/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api;

/**
 * Receives the result of a task which runs on another thread.
 *
 * @param <T> type of the result
 */
public interface Callback<T> {
    /**
     * Handle the result.
     *
     * @param response result of the task
     */
    void run(T response);
}

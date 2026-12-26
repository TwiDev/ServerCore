/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.squad;

import com.google.gson.Gson;
import eu.snk.api.squad.SquadRequest;

import java.util.HashMap;
import java.util.UUID;

/** Requests to join a squad, saved as JSON for a player or a squad. The names of the fields must not change. */
public class SnkSquadRequests {
    private HashMap<UUID, SquadRequest> requests = new HashMap<>();

    private UUID currentSquadRequest = null;

    /** Create an empty list. */
    public SnkSquadRequests() {}

    /**
     * Create a list.
     *
     * @param requests requests, by identifier
     */
    public SnkSquadRequests(HashMap<UUID, SquadRequest> requests) {
        this.requests = requests;
    }

    /** {@return the requests, by identifier} */
    public HashMap<UUID, SquadRequest> getRequests() {
        return requests;
    }

    /** {@return the list as JSON} */
    public String toJson() {
        return new Gson().toJson(this);
    }

    /**
     * Read a list.
     *
     * @param json list as JSON
     * @return the list
     */
    public static SnkSquadRequests fromJson(String json) {
        return new Gson().fromJson(json, SnkSquadRequests.class);
    }

    /**
     * Replace the requests.
     *
     * @param requests requests, by identifier
     */
    public void setRequests(HashMap<UUID, SquadRequest> requests) {
        this.requests = requests;
    }

    /** {@return the identifier of the request which is waiting for an answer, or null} */
    public UUID getCurrentSquadRequest() {
        return currentSquadRequest;
    }

    /**
     * Change the request which is waiting for an answer.
     *
     * @param currentSquadRequest identifier of the request, or null
     */
    public void setCurrentSquadRequest(UUID currentSquadRequest) {
        this.currentSquadRequest = currentSquadRequest;
    }
}

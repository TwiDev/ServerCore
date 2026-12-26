/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import eu.snk.api.lang.Lang;
import java.util.UUID;

/** Request of a player to join a squad. It is saved as JSON: the names of the fields must not change. */
public class SquadRequest {
    private long createdTime;
    private String name, squad;
    private UUID uuid, requestUUID;

    private String message;

    private RequestState requestState = RequestState.PENDING;

    /**
     * Create a request with a random identifier.
     *
     * @param squad name of the squad
     * @param name name of the player
     * @param uuid unique id of the player
     * @param message text written by the player
     */
    public SquadRequest(String squad, String name, UUID uuid, String message) {
        this(squad, name, uuid, message, UUID.randomUUID());
    }

    /**
     * Create a request.
     *
     * @param squad name of the squad
     * @param name name of the player
     * @param uuid unique id of the player
     * @param message text written by the player
     * @param random identifier of the request
     */
    public SquadRequest(String squad, String name, UUID uuid, String message, UUID random) {
        this.squad = squad;
        this.name = name;
        this.uuid = uuid;
        this.message = message;
        this.requestUUID = random;
        this.createdTime = System.currentTimeMillis();
    }

    /**
     * Change the state.
     *
     * @param requestState new state
     */
    public void setRequestState(RequestState requestState) {
        this.requestState = requestState;
    }

    /**
     * Change the identifier.
     *
     * @param requestUUID new identifier
     */
    public void setRequestUUID(UUID requestUUID) {
        this.requestUUID = requestUUID;
    }

    /**
     * Change the squad.
     *
     * @param squad name of the squad
     */
    public void setSquad(String squad) {
        this.squad = squad;
    }

    /** {@return the identifier of the request} */
    public UUID getRequestUUID() {
        return requestUUID;
    }

    /** {@return the name of the squad} */
    public String getSquad() {
        return squad;
    }

    /** {@return the state of the request} */
    public RequestState getRequestState() {
        return requestState;
    }

    /** {@return the name of the player} */
    public String getName() {
        return name;
    }

    /**
     * Change the name of the player.
     *
     * @param name new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /** {@return the unique id of the player} */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Change the player.
     *
     * @param uuid unique id of the player
     */
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    /** {@return the text written by the player} */
    public String getMessage() {
        return message;
    }

    /**
     * Change the text.
     *
     * @param message new text
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /** {@return the timestamp of the request, in milliseconds} */
    public long getCreatedTime() {
        return createdTime;
    }

    /**
     * Change the date of the request.
     *
     * @param createdTime timestamp in milliseconds
     */
    public void setCreatedTime(long createdTime) {
        this.createdTime = createdTime;
    }

    /** States of a request. */
    public enum RequestState {
        /** Waiting for an answer. */
        PENDING(Lang.get("squad-requests.pending.name"), Lang.get("squad-requests.pending.color")),
        /** Accepted by the squad. */
        ACCEPTED(Lang.get("squad-requests.accepted.name"), Lang.get("squad-requests.accepted.color")),
        /** Refused by the squad. */
        DECLINED(Lang.get("squad-requests.declined.name"), Lang.get("squad-requests.declined.color")),
        /** Not useful anymore. */
        ARCHIVED(Lang.get("squad-requests.archived.name"), Lang.get("squad-requests.archived.color"));

        final String name, color;

        RequestState(String name, String color) {
            this.name = name;
            this.color = color;
        }

        /** {@return the name displayed to the players} */
        public String getName() {
            return name;
        }

        /** {@return the color code of the name} */
        public String getColor() {
            return color;
        }
    }
}

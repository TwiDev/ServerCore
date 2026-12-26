/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock;

/** Identifiers of the forms shown to the Bedrock players. */
public enum FormID {
    /** Welcome message. */
    WELCOME,
    /** Waiting for the connection. */
    CONNECTING,
    /** Error message. */
    ERROR;

    private final boolean handlesNull;

    private static final FormID[] VALUES = values();

    FormID() {
        this(false);
    }

    FormID(boolean handlesNull) {
        this.handlesNull = handlesNull;
    }

    /**
     * Find a form.
     *
     * @param id number of the form
     * @return the form, or {@link #ERROR} if the number is unknown
     */
    public static FormID fromId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : ERROR;
    }

    /** {@return if the form accepts to be closed without answer} */
    public boolean isHandlesNull() {
        return handlesNull;
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store;

import eu.snk.api.lang.Lang;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Labels added to the name of an offer. */
@AllArgsConstructor
@Getter
public enum StoreTags {
    /** New offer. */
    NEW(Lang.get("store.tags.new")),
    /** Popular offer. */
    FAMOUS(Lang.get("store.tags.famous")),
    /** Offer on sale. */
    REDUCTION(Lang.get("store.tags.reduction"));

    /** Text of the label. */
    private final String displayName;
}

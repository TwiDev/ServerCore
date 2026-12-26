/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.offers;

import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.store.StoreOffer;

/** Offer displayed in the purchases of a player. */
public interface OfferEnum {
    /** {@return the name of the offer} */
    String getDisplayName();

    /** {@return the item displayed in the menu} */
    CustomItemStack getIcon();

    /** {@return the offer, to use it} */
    StoreOffer getOffer();
}

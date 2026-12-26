/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store;

import eu.snk.api.lang.Lang;
import eu.snk.api.utils.CustomItemStack;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/** Categories of the store. */
@AllArgsConstructor
@Getter
public enum StoreOfferType {
    /** Boosters. */
    BOOSTER(new CustomItemStack(Material.EXPERIENCE_BOTTLE), Lang.get("store.categories.booster.name"),
            Lang.get("store.categories.booster.description"), false, true),
    /** Ranks. */
    RANK(new CustomItemStack(Material.NETHER_STAR), Lang.get("store.categories.rank.name"), Lang.get("store.categories.rank.description"),
            true, false),
    /** Chests. */
    CHESTS(StoreItems.BROWN_CHEST, Lang.get("store.categories.chests.name"), Lang.get("store.categories.chests.description"), false, true),
    /** Cosmetics. */
    COSMETICS(StoreItems.BROWN_CHEST, Lang.get("store.categories.cosmetics.name"), Lang.get("store.categories.cosmetics.description"),
            false, false),
    /** Pass which changes the army corps of a game profile. */
    DEGRADE(new CustomItemStack(Material.NAME_TAG), Lang.get("store.categories.degrade.name"),
            Lang.get("store.categories.degrade.description"), false, true);

    /** Item displayed in the menu. */
    private final ItemStack icon;

    /** Name and description of the category. */
    private final String displayName, description;

    /** If the offers are applied at once, without going through the purchases. */
    private final boolean isUnique;

    /** If the offers disappear once used. */
    private final boolean isUsage;
}

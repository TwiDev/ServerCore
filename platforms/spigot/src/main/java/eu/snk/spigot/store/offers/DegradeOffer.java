/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.offers;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.StoreOfferType;
import eu.snk.spigot.store.StoreTags;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Pass which lets a player change the army corps of his game profile. */
public class DegradeOffer extends StoreOffer {
    /** Create the offer. */
    public DegradeOffer() {
        super(StoreOfferType.DEGRADE, "degradePass", Lang.get("store.offers.degrade.name"), StoreOfferType.DEGRADE.getDescription(),
                new CustomItemStack(Material.NAME_TAG), 499, StoreTags.NEW);
    }

    @Override
    public boolean onPreBought(Player player, SnkPlayer snkPlayer) {
        if (snkPlayer.isQuestDataExists("army")) {
            return true;
        }

        player.sendMessage(Lang.get("store.offers.degrade.no-army"));

        return false;
    }

    @Override
    public void onBought(Player player, SnkPlayer snkPlayer) {}

    @Override
    public boolean onActive(Player player, SnkPlayer snkPlayer) {
        snkPlayer.delQuestData("army");

        player.sendMessage(Lang.get("store.offers.degrade.success"));
        player.chat("/army");
        return true;
    }
}

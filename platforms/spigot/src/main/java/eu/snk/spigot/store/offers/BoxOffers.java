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
import eu.snk.spigot.store.StoreItems;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.StoreOfferType;
import eu.snk.spigot.store.StoreTags;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Chests, opened with a key. */
public class BoxOffers extends StoreOffer {
    private final StoreBox storeBox;

    /**
     * Create the offer.
     *
     * @param storeBox chest to sell
     */
    public BoxOffers(StoreBox storeBox) {
        super(StoreOfferType.CHESTS, storeBox.toString().toLowerCase(), storeBox.getPrefix() + storeBox.getDisplayName(),
                Lang.get("store.offers.chest.description", "content",
                        (storeBox == StoreBox.PACK) ? Lang.get("store.offers.chest.pack-content") : ""),
                new CustomItemStack(storeBox.getIcon()), storeBox.getPrice(), (storeBox == StoreBox.BESTIAL) ? StoreTags.FAMOUS : null);

        this.storeBox = storeBox;
    }

    @Override
    public boolean onPreBought(Player player, SnkPlayer snkPlayer) {
        return true;
    }

    @Override
    public void onBought(Player player, SnkPlayer snkPlayer) {}

    @Override
    public boolean onActive(Player player, SnkPlayer snkPlayer) {
        player.closeInventory();
        player.sendMessage(Lang.get("store.offers.chest.received"));

        if (storeBox == StoreBox.PACK) {
            giveKeys(player, StoreBox.COLOSSAL, 3);
            giveKeys(player, StoreBox.BESTIAL, 2);
            giveKeys(player, StoreBox.ORIGINAL, 1);
        } else {
            giveKeys(player, storeBox, 1);
        }

        return true;
    }

    private static void giveKeys(Player player, StoreBox box, int amount) {
        for (int i = 0; i < amount; i++) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "crates giveKey " + box.getCrateName() + " " + player.getName());
        }
    }

    /** Chests of the store. */
    @Getter
    @AllArgsConstructor
    public enum StoreBox implements OfferEnum {
        /** Colossal chest. */
        COLOSSAL(Lang.get("store.chests.colossal.color"), Lang.get("store.chests.colossal.name"), 249, 1, "colossal", "colossal_crate",
                StoreItems.RED_CHEST),
        /** Bestial chest. */
        BESTIAL(Lang.get("store.chests.bestial.color"), Lang.get("store.chests.bestial.name"), 349, 1, "bestial", "beast_chest",
                StoreItems.CYAN_CHEST),
        /** Original chest. */
        ORIGINAL(Lang.get("store.chests.original.color"), Lang.get("store.chests.original.name"), 499, 1, "original", "origins_crate",
                StoreItems.BLACK_CHEST),
        /** Three colossal chests, two bestial chests and one original chest. */
        PACK(Lang.get("store.chests.pack.color"), Lang.get("store.chests.pack.name"), 1499, 4, "pack", "pack_crate",
                StoreItems.GILDED_ITEM);

        /** Color of the name. */
        final String prefix;
        /** Name displayed to the players. */
        final String displayName;
        /** Price in Titan Coins. */
        final int price;
        /** Number of icons displayed in the store. */
        final int amount;
        /** Name saved in the database. */
        final String givenName;
        /** Name of the chest in the plugin which opens it. */
        final String crateName;
        /** Item displayed in the store. */
        final CustomItemStack icon;

        @Override
        public StoreOffer getOffer() {
            return new BoxOffers(this);
        }

        @Override
        public CustomItemStack getIcon() {
            return icon;
        }
    }
}

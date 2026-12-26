/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedGenerator;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.Title;
import eu.snk.spigot.store.inventories.StoreConfirmationGUI;
import eu.snk.spigot.store.inventories.StoreInventory;
import eu.snk.spigot.store.offers.BoosterOffers;
import eu.snk.spigot.store.offers.BoxOffers;
import eu.snk.spigot.store.offers.CosmeticsOffers;
import eu.snk.spigot.store.offers.DegradeOffer;
import eu.snk.spigot.store.offers.OfferEnum;
import eu.snk.spigot.store.offers.RankOffers;
import eu.snk.spigot.util.FireworkUtils;
import eu.snk.spigot.util.MessageUtils;
import eu.snk.spigot.util.Toasts;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * Offer of the store, paid with Titan Coins.
 *
 * <p>The player clicks on the icon, {@link #onPreBought(Player, SnkPlayer)} checks if he can buy the offer, then he confirms in another
 * menu. The offer is kept in his purchases until he uses it, which calls {@link #onActive(Player, SnkPlayer)}. The offers of a unique
 * type are applied at once in {@link #onBought(Player, SnkPlayer)}.
 */
@Getter
@Setter
public abstract class StoreOffer {
    private static final TimeBasedGenerator timeBasedGenerator = Generators.timeBasedGenerator();

    /** Name saved in the database, and name displayed in the store. */
    private final String name, displayName;

    /** Price in Titan Coins. */
    private final int basePrice;

    /** Label added to the name, or null. */
    private final StoreTags storeTags;

    /** Category of the offer. */
    private final StoreOfferType storeOfferType;

    /** Item displayed in the store. */
    private CustomItemStack icon;

    /** Description displayed in the store. */
    private String lore;

    /**
     * Create an offer.
     *
     * @param storeOfferType category of the offer
     * @param name name saved in the database
     * @param displayName name displayed in the store
     * @param lore description
     * @param icon item displayed in the store
     * @param basePrice price in Titan Coins
     * @param storeTags label added to the name, or null
     */
    public StoreOffer(StoreOfferType storeOfferType, String name, String displayName, String lore, CustomItemStack icon, int basePrice,
            StoreTags storeTags) {
        this.name = name;
        this.displayName = displayName;
        this.lore = lore;
        this.icon = icon;
        this.basePrice = basePrice;
        this.storeTags = storeTags;
        this.storeOfferType = storeOfferType;

        this.icon.setName(displayName + (storeTags != null ? " " + storeTags.getDisplayName() : ""));
        this.icon.setLore(Lang.get("store.offer.description", "description", lore, "price", basePrice));

        this.icon.setAction(this::askConfirmation);
    }

    private void askConfirmation(Player player) {
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());

        if (!this.onPreBought(player, snkPlayer)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
        new StoreConfirmationGUI((p, confirmType)
                                         -> onConfirmation(p, snkPlayer, confirmType),
                displayName.replace("§l", ""), Lang.get("store.purchase.title", "offer", displayName),
                Lang.get("store.purchase.description", "price", basePrice), Material.EMERALD)
                .openGui(player);
    }

    private void onConfirmation(Player player, SnkPlayer snkPlayer, StoreConfirmationGUI.ConfirmType confirmType) {
        if (confirmType != StoreConfirmationGUI.ConfirmType.ACCEPT) {
            player.sendMessage(Lang.get("store.purchase.cancelled"));
        } else if (snkPlayer.getSolde() < basePrice) {
            player.sendMessage(Lang.get("store.purchase.not-enough", "amount", basePrice - snkPlayer.getSolde()));
        } else {
            player.closeInventory();
            buy(player, snkPlayer);
            return;
        }

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_DESTROY, 1, 1);
        new StoreInventory(storeOfferType).openGui(player);
    }

    private void buy(Player player, SnkPlayer snkPlayer) {
        snkPlayer.setSolde(snkPlayer.getSolde() - basePrice);

        // Unique offers are applied immediately, the others are kept in the purchases of the player
        if (!storeOfferType.isUnique()) {
            snkPlayer.setStoreData(getStoredName(), getStoredData());
        }

        this.onBought(player, snkPlayer);

        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
        FireworkUtils.spawnFirework(player.getLocation());
        Title.sendTitle(player, Lang.get("store.purchase.thanks-title"), Lang.get("store.purchase.thanks-subtitle"), 20, 60, 20);

        MessageUtils.MessageButton[] buttons = {
                new MessageUtils.MessageButton(Lang.get("store.purchase.my-purchases"), Lang.get("store.purchase.my-purchases-hover"),
                        new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/use")),
                new MessageUtils.MessageButton(Lang.get("store.purchase.store"), Lang.get("store.purchase.store-hover"),
                        new ClickEvent(ClickEvent.Action.OPEN_URL, Lang.get("links.store"))),
                new MessageUtils.MessageButton(Lang.get("store.purchase.discord"), Lang.get("store.purchase.discord-hover"),
                        new ClickEvent(ClickEvent.Action.OPEN_URL, Lang.get("links.discord")))};

        MessageUtils.sendParagraphMessage(player, Lang.get("store.name"), Lang.get("store.purchase.subtitle"), buttons,
                Lang.get("store.purchase.line-1"), Lang.get("store.purchase.line-2"));
        Toasts.send(player, "gold_ingot", Lang.get("store.purchase.toast", "offer", displayName), Lang.get("notification.title"));
    }

    /**
     * Check if a player can buy the offer, and explain why if he cannot.
     *
     * @param player Bukkit player
     * @param snkPlayer player
     * @return true if he can buy it
     */
    public abstract boolean onPreBought(Player player, SnkPlayer snkPlayer);
    /**
     * Called once the offer is paid.
     *
     * @param player Bukkit player
     * @param snkPlayer player
     */
    public abstract void onBought(Player player, SnkPlayer snkPlayer);

    /**
     * Called when the player uses the offer.
     *
     * @param player Bukkit player
     * @param snkPlayer player
     * @return true if the offer was used and must be removed from the purchases
     */
    public abstract boolean onActive(Player player, SnkPlayer snkPlayer);

    /** {@return a new unique key for the purchases of the player} */
    public String getStoredName() {
        return name + "£" + timeBasedGenerator.generate().toString();
    }

    /** {@return the value saved in the purchases of the player} */
    public Object getStoredData() {
        return true;
    }

    /**
     * Create the icon for a player.
     *
     * @param snkPlayer player who sees the store
     * @return the icon
     */
    public CustomItemStack getAsItem(SnkPlayer snkPlayer) {
        return icon;
    }

    /**
     * Find an offer from the name saved in the database.
     *
     * @param raw saved name
     * @return the offer
     */
    public static OfferEnum getDisplayNameFromRaw(String raw) {
        if (raw.equals("degradePass")) {
            final DegradeOffer degradeOffer = new DegradeOffer();

            return new OfferEnum() {
                @Override
                public String getDisplayName() {
                    return Lang.get("store.offers.degrade.name");
                }

                @Override
                public CustomItemStack getIcon() {
                    return new CustomItemStack(Material.NAME_TAG);
                }

                @Override
                public StoreOffer getOffer() {
                    return degradeOffer;
                }
            };
        }

        for (RankOffers.StoreRanks value : RankOffers.StoreRanks.values()) {
            if (value.toString().toLowerCase().equals(raw)) {
                return value;
            }
        }

        for (BoosterOffers.StoreBooster value : BoosterOffers.StoreBooster.values()) {
            if (value.toString().toLowerCase().equals(raw)) {
                return value;
            }
        }

        for (BoxOffers.StoreBox value : BoxOffers.StoreBox.values()) {
            if (value.toString().toLowerCase().equals(raw)) {
                return value;
            }
        }

        for (CosmeticsOffers.StoreCosmetics value : CosmeticsOffers.StoreCosmetics.values()) {
            if (value.toString().toLowerCase().equals(raw)) {
                return value;
            }
        }

        return new OfferEnum() {
            @Override
            public String getDisplayName() {
                return Lang.get("store.offers.unknown");
            }

            @Override
            public CustomItemStack getIcon() {
                return new CustomItemStack(Material.BARRIER);
            }

            @Override
            public StoreOffer getOffer() {
                return null;
            }
        };
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.inventories;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.store.StoreItems;
import eu.snk.spigot.store.StoreOfferType;
import eu.snk.spigot.store.offers.BoosterOffers;
import eu.snk.spigot.store.offers.BoxOffers;
import eu.snk.spigot.store.offers.CosmeticsOffers;
import eu.snk.spigot.store.offers.DegradeOffer;
import eu.snk.spigot.store.offers.RankOffers;
import eu.snk.spigot.util.MessageUtils;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** Menu of the store: a list of categories on the left, and the offers of the open category. */
public class StoreInventory extends CustomGUI {
    private static final int[] PANES = new int[] {1, 10, 19, 28, 37, 46};

    private final StoreOfferType storeOfferType;

    /** Open the home page. */
    public StoreInventory() {
        this(null);
    }

    /**
     * Open a category.
     *
     * @param storeOfferType category to open, or null for the home page
     */
    public StoreInventory(StoreOfferType storeOfferType) {
        super(6,
                Lang.get("store.title", "category",
                        (storeOfferType != null) ? storeOfferType.getDisplayName() : Lang.get("store.home.name")));

        this.storeOfferType = storeOfferType;
    }

    @Override
    public void openGui(Player player) {
        if (CoreSpigot.getInstance().getServerType() != SnkServerType.MAIN
                && CoreSpigot.getInstance().getServerType() != SnkServerType.DEV) {
            player.sendMessage(Lang.get("command.game-server-only"));
            return;
        }

        super.openGui(player);
    }

    @Override
    protected void buildGui(SnkPlayer snkPlayer, InteractInventory inventory) {
        final CustomItemStack pane = new CustomItemStack(Material.GRAY_STAINED_GLASS_PANE);

        for (int i : PANES) {
            inventory.setItem(i, pane);
        }

        inventory.setItem(0,
                new CustomItemStack(StoreItems.HOME_ITEM)
                        .setName(Lang.get("store.home.item", "color",
                                storeOfferType == null ? Lang.get("store.selected-color") : Lang.get("store.category-color")))
                        .setLore(Lang.get("store.home.description"))
                        .setLoreAction(Lang.get("store.open-category"))
                        .setAction(player -> {
                            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

                            new StoreInventory().openGui(player);
                        }));

        if (storeOfferType == null) {
            inventory.setItem(1, new CustomItemStack(Material.BLACK_STAINED_GLASS_PANE));
        }

        this.addCategories(inventory);
        this.addPlayerItems(snkPlayer, inventory);

        if (storeOfferType == null) {
            this.addHomeOffers(snkPlayer, inventory);
            return;
        }

        switch (storeOfferType) {
            case BOOSTER:
                this.addBoosters(snkPlayer, inventory);
                break;
            case RANK:
                this.addRanks(snkPlayer, inventory);
                break;
            case CHESTS:
                this.addChests(snkPlayer, inventory);
                break;
            default:
                // The other categories only appear on the home page
                break;
        }
    }

    /**
     * Money of the player and link to his purchases.
     */
    private void addPlayerItems(SnkPlayer snkPlayer, InteractInventory inventory) {
        inventory.setItem(inventory.getSize() - 1,
                new CustomItemStack(StoreItems.COINS)
                        .setName(Lang.get("store.wallet.name"))
                        .setLore(Lang.get("store.wallet.description", "amount", snkPlayer.getSolde()))
                        .setAction(StoreInventory::sendNotEnoughPB));

        inventory.setItem(inventory.getSize() - 2,
                new CustomItemStack(Material.NAME_TAG)
                        .setName(Lang.get("store.my-purchases.name"))
                        .setLore(Lang.get("store.my-purchases.description"))
                        .setAction((player, clickType) -> {
                            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                            new CollectibleInventory().openGui(player);
                        }));
    }

    /**
     * List of the categories, on the left.
     */
    private void addCategories(InteractInventory inventory) {
        int i = 18;

        for (StoreOfferType offer : StoreOfferType.values()) {
            if (i >= inventory.getSize()) break;
            if (offer == StoreOfferType.COSMETICS || offer == StoreOfferType.DEGRADE) continue;

            if (offer == storeOfferType) {
                inventory.setItem(i + 1, new CustomItemStack(Material.BLACK_STAINED_GLASS_PANE));
            }

            inventory.setItem(i,
                    new CustomItemStack(offer.getIcon())
                            .setName((storeOfferType != null && storeOfferType == offer ? Lang.get("store.selected-color")
                                                                                        : Lang.get("store.category-color"))
                                    + offer.getDisplayName())
                            .setLore(Lang.get("store.category-description", "description", offer.getDescription()))
                            .setLoreAction(Lang.get("store.open-category"))
                            .setAction(player -> {
                                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

                                new StoreInventory(offer).openGui(player);
                            }));

            i += 9;
        }
    }

    /**
     * Offers of every category, displayed on the home page.
     */
    private void addHomeOffers(SnkPlayer snkPlayer, InteractInventory inventory) {
        inventory.setItem(12, new BoosterOffers(BoosterOffers.StoreBooster.SOLDIER_BOOSTER_2).getAsItem(snkPlayer));
        inventory.setItem(13, new BoxOffers(BoxOffers.StoreBox.BESTIAL).getAsItem(snkPlayer));
        inventory.setItem(14, new RankOffers(RankOffers.StoreRanks.SUBSCRIBER).getAsItem(snkPlayer));
        inventory.setItem(15, new DegradeOffer().getAsItem(snkPlayer));

        RankList rankList = snkPlayer.getRank();

        inventory.setItem(30, new CosmeticsOffers(CosmeticsOffers.StoreCosmetics.CAPE, rankList).getAsItem(snkPlayer));
        inventory.setItem(31, new CosmeticsOffers(CosmeticsOffers.StoreCosmetics.COURONNE, rankList).getAsItem(snkPlayer));
        inventory.setItem(32, new CosmeticsOffers(CosmeticsOffers.StoreCosmetics.ECHARPE, rankList).getAsItem(snkPlayer));
        inventory.setItem(33, new CosmeticsOffers(CosmeticsOffers.StoreCosmetics.LUNETTES, rankList).getAsItem(snkPlayer));
        inventory.setItem(34, new CosmeticsOffers(CosmeticsOffers.StoreCosmetics.EREN_KEY, rankList).getAsItem(snkPlayer));
    }

    /**
     * Boosters.
     */
    private void addBoosters(SnkPlayer snkPlayer, InteractInventory inventory) {
        inventory.setItem(12, new BoosterOffers(BoosterOffers.StoreBooster.SOLDIER_BOOSTER_2).getAsItem(snkPlayer));
        inventory.setItem(14, new BoosterOffers(BoosterOffers.StoreBooster.JOBS_BOOSTER_2).getAsItem(snkPlayer));
        inventory.setItem(16, new BoosterOffers(BoosterOffers.StoreBooster.FREE_DUNGEON_BOOSTER).getAsItem(snkPlayer));
    }

    /**
     * Ranks and their advantages.
     */
    private void addRanks(SnkPlayer snkPlayer, InteractInventory inventory) {
        inventory.setItem(3,
                new CustomItemStack(Material.NAME_TAG)
                        .setName(Lang.get("store.advantages.support.name"))
                        .setLore(RankOffers.SUPPORT_ADVANTAGES));
        inventory.setItem(5,
                new CustomItemStack(Material.NAME_TAG)
                        .setName(Lang.get("store.advantages.premium.name"))
                        .setLore(RankOffers.PREMIUM_ADVANTAGES));
        inventory.setItem(7,
                new CustomItemStack(Material.NAME_TAG)
                        .setName(Lang.get("store.advantages.subscriber.name"))
                        .setLore(RankOffers.SUBSCRIBER_ADVANTAGES));

        inventory.setItem(21, new RankOffers(RankOffers.StoreRanks.SUPPORT).getAsItem(snkPlayer));
        inventory.setItem(23, new RankOffers(RankOffers.StoreRanks.PREMIUM).getAsItem(snkPlayer));
        inventory.setItem(25, new RankOffers(RankOffers.StoreRanks.SUBSCRIBER).getAsItem(snkPlayer));
        inventory.setItem(39, new RankOffers(RankOffers.StoreRanks.LIFE_TIME_SUPPORT).getAsItem(snkPlayer));
        inventory.setItem(41, new RankOffers(RankOffers.StoreRanks.LIFE_TIME_PREMIUM).getAsItem(snkPlayer));
        inventory.setItem(43, new RankOffers(RankOffers.StoreRanks.LIFE_TIME_SUBSCRIBER).getAsItem(snkPlayer));
    }

    /**
     * Chests, and access to the chests given with the ranks.
     */
    private void addChests(SnkPlayer snkPlayer, InteractInventory inventory) {
        inventory.setItem(12, new BoxOffers(BoxOffers.StoreBox.COLOSSAL).getAsItem(snkPlayer));
        inventory.setItem(14, new BoxOffers(BoxOffers.StoreBox.BESTIAL).getAsItem(snkPlayer));
        inventory.setItem(16, new BoxOffers(BoxOffers.StoreBox.ORIGINAL).getAsItem(snkPlayer));

        inventory.setItem(inventory.getSize() - 3,
                new CustomItemStack(StoreItems.CLAIM_ITEM)
                        .setName(Lang.get("store.rewards.name"))
                        .setLore(Lang.get("store.rewards.description"))
                        .setAction(player -> {
                            player.closeInventory();
                            player.chat("/reward");
                        }));
        inventory.setItem(32, new BoxOffers(BoxOffers.StoreBox.PACK).getAsItem(snkPlayer));
    }

    /**
     * Explain to a player where to buy Titan Coins.
     *
     * @param player player who reads the message
     */
    public static void sendNotEnoughPB(Player player) {
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 10, 1);
        MessageUtils.sendParagraphMessage(player, Lang.get("store.name"), Lang.get("store.buy-coins.subtitle"),
                new MessageUtils.MessageButton[] {new MessageUtils.MessageButton(Lang.get("store.buy-coins.button"),
                        Lang.get("store.buy-coins.button-hover"), new ClickEvent(ClickEvent.Action.OPEN_URL, Lang.get("links.store")))},
                Lang.get("store.buy-coins.line-1"), Lang.get("store.buy-coins.line-2"));
    }

    /** {@return the open category, or null on the home page} */
    public StoreOfferType getStoreOfferType() {
        return storeOfferType;
    }
}

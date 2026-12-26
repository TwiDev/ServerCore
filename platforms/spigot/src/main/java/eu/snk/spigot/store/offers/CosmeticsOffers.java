/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.offers;

import eu.snk.api.events.PlayerRemoveCosmeticEvent;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.StoreOfferType;
import eu.snk.spigot.store.StoreTags;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** Cosmetics worn by the player. The price depends on the rank. */
public class CosmeticsOffers extends StoreOffer {
    private final StoreCosmetics storeCosmetics;

    /**
     * Create the offer.
     *
     * @param storeCosmetics cosmetic to sell
     * @param rankList rank of the player, which gives the discount
     */
    public CosmeticsOffers(StoreCosmetics storeCosmetics, RankList rankList) {
        super(StoreOfferType.COSMETICS, storeCosmetics.toString().toLowerCase(),
                Lang.get("store.offers.cosmetic.name", "cosmetic", storeCosmetics.getDisplayName()),
                Lang.get("store.offers.cosmetic.description", "discount",
                        rankList.getCosmeticReduc() > 0 ? Lang.get("store.offers.cosmetic.discount", "percent", rankList.getCosmeticReduc(),
                                                                  "price", storeCosmetics.getCost())
                                                        : ""),
                new CustomItemStack(storeCosmetics.getMaterial()).setTexture(storeCosmetics.getModel()),
                (int) (storeCosmetics.getCost() - ((rankList.getCosmeticReduc() / 100d) * storeCosmetics.getCost())), StoreTags.NEW);

        this.storeCosmetics = storeCosmetics;
    }

    @Override
    public boolean onPreBought(Player player, SnkPlayer snkPlayer) {
        if (snkPlayer.getStoreData().keySet().stream().anyMatch(s -> s.startsWith(storeCosmetics.toString().toLowerCase()))) {
            player.sendMessage(Lang.get("store.offers.cosmetic.already-owned"));
            return false;
        }

        return true;
    }

    @Override
    public void onBought(Player player, SnkPlayer snkPlayer) {}

    @Override
    public boolean onActive(Player player, SnkPlayer snkPlayer) {
        if (player.getInventory().getHelmet() != null && player.getInventory().getHelmet().hasItemMeta()
                && player.getInventory().getHelmet().getType() == Material.DIAMOND_HOE) {
            // Disable

            player.sendMessage(Lang.get("store.offers.cosmetic.disabled"));

            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 0.5f);

            Bukkit.getScheduler().runTask(CoreSpigot.getInstance(), () -> {
                CoreSpigot.getInstance().getServer().getPluginManager().callEvent(
                        new PlayerRemoveCosmeticEvent(snkPlayer, player, player.getInventory().getHelmet()));
            });
            return true;
        }

        if (player.getInventory().getHelmet() == null) {
            player.getInventory().setHelmet(new CustomItemStack(Material.DIAMOND_HOE).setName(Lang.get("store.offers.cosmetic.item.name")));
        }

        ItemStack helmet = player.getInventory().getHelmet();

        helmet.setType(Material.DIAMOND_HOE);

        ItemMeta itemMeta = helmet.getItemMeta();
        if (itemMeta == null) return false;

        itemMeta.setCustomModelData(storeCosmetics.getModel());
        List<String> lore = itemMeta.getLore() == null ? new ArrayList<>() : itemMeta.getLore();
        lore.add("");
        lore.add(Lang.get("store.offers.cosmetic.item.cosmetic", "cosmetic", storeCosmetics.getDisplayName()));
        lore.add(Lang.get("store.offers.cosmetic.item.hint"));
        itemMeta.setLore(lore);
        helmet.setItemMeta(itemMeta);
        player.getInventory().setHelmet(helmet);
        player.sendMessage(Lang.get("store.offers.cosmetic.enabled", "cosmetic", storeCosmetics.getDisplayName()));
        player.closeInventory();

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1.5f);

        return true;
    }

    /** Cosmetics of the store. */
    @Getter
    @AllArgsConstructor
    public enum StoreCosmetics implements OfferEnum {
        /** Scarf. */
        ECHARPE(Lang.get("store.cosmetics.echarpe"), Material.DIAMOND_HOE, 1, 349, null),
        /** Cape. */
        CAPE(Lang.get("store.cosmetics.cape"), Material.DIAMOND_HOE, 2, 349, StoreTags.FAMOUS),
        /** Glasses. */
        LUNETTES(Lang.get("store.cosmetics.lunettes"), Material.DIAMOND_HOE, 3, 299, null),
        /** Crown. */
        COURONNE(Lang.get("store.cosmetics.couronne"), Material.DIAMOND_HOE, 4, 399, StoreTags.FAMOUS),
        /** Key. */
        EREN_KEY(Lang.get("store.cosmetics.eren-key"), Material.DIAMOND_HOE, 5, 299, null);

        /** Name displayed to the players. */
        final String displayName;
        /** Material of the item, whose texture comes from the resource pack. */
        final Material material;
        /** Number of the texture in the resource pack. */
        final int model;
        /** Price in Titan Coins, before the discount of the rank. */
        final int cost;
        /** Label added to the name, or null. */
        final StoreTags tags;

        @Override
        public CustomItemStack getIcon() {
            return new CustomItemStack(material).setTexture(model);
        }

        @Override
        public StoreOffer getOffer() {
            return new CosmeticsOffers(this, RankList.PLAYER);
        }
    }
}

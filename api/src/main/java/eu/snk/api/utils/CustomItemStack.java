/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import eu.snk.api.ui.inventory.ItemAction;
import eu.snk.api.ui.inventory.ItemInteract;
import eu.snk.api.ui.inventory.ItemSimpleAction;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.material.MaterialData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Item with a name, a description and an action. Every method returns the item, so the calls can be chained:
 *
 * <pre>{@code
 * new CustomItemStack(Material.PAPER)
 *         .setName("Help")
 *         .setLore("First line\nSecond line")
 *         .setAction(player -> player.chat("/help"));
 * }</pre>
 */
public class CustomItemStack extends ItemStack {
    /** {@return an arrow which goes back to the previous menu. The action must be added} */
    public static CustomItemStack getBackGuiItem() {
        return new CustomItemStack(Material.ARROW).setName("§aRetour");
    }

    /** {@return a barrier which closes the menu. The action must be added} */
    public static CustomItemStack getCloseGuiItem() {
        return new CustomItemStack(Material.BARRIER).setName("§cFermer");
    }

    private ItemAction action = null;

    private ItemSimpleAction simpleAction = null;

    private ItemInteract interactAction = null;

    /**
     * Copy an item.
     *
     * @param item item to copy
     * @param displayName name of the item, or null
     * @param lore description of the item, or null
     */
    public CustomItemStack(ItemStack item, String displayName, String lore) {
        super(item);
        this.setName(displayName);
        this.setLore(lore);
    }

    /**
     * Copy an item.
     *
     * @param item item to copy
     * @param displayName name of the item, or null
     */
    public CustomItemStack(ItemStack item, String displayName) {
        super(item);
        this.setName(displayName);
    }

    /**
     * Copy an item.
     *
     * @param item item to copy
     */
    public CustomItemStack(ItemStack item) {
        super(item);
    }

    /**
     * Create items with a variant.
     *
     * @param material material of the items
     * @param amount number of items
     * @param data former variant of the material
     */
    public CustomItemStack(Material material, int amount, byte data) {
        super(material, amount, data);
    }

    /**
     * Create items.
     *
     * @param material material of the items
     * @param amount number of items
     */
    public CustomItemStack(Material material, int amount) {
        super(material, amount);
    }

    /**
     * Create an item.
     *
     * @param material material of the item
     */
    public CustomItemStack(Material material) {
        super(material);
    }

    /**
     * Change the description, and hide the attributes added by Minecraft.
     *
     * @param lore lines separated by {@code \n}. Nothing changes if it is empty
     * @return this object
     */
    public CustomItemStack setLore(String lore) {
        if (lore == null || lore.isEmpty()) {
            return this;
        }

        ItemMeta meta = this.getItemMeta();

        // Remove attributes
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.addItemFlags(ItemFlag.HIDE_DESTROYS);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_PLACED_ON);
        meta.addItemFlags(ItemFlag.HIDE_POTION_EFFECTS);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);

        // Set Lore on ItemMeta
        lore = ChatColor.translateAlternateColorCodes('&', lore);
        String[] loreString = lore.split("\n");
        meta.setLore(new ArrayList<>(Arrays.asList(loreString)));
        this.setItemMeta(meta);

        return this;
    }

    /**
     * Change the name.
     *
     * @param displayName new name. Nothing changes if it is empty
     * @return this object
     */
    public CustomItemStack setName(String displayName) {
        if (displayName == null || displayName.isEmpty()) {
            return this;
        }

        ItemMeta meta = this.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));
        this.setItemMeta(meta);

        return this;
    }

    /**
     * Change the color of a leather armor.
     *
     * @param color new color
     * @return this object
     */
    public CustomItemStack setLeatherColor(Color color) {
        LeatherArmorMeta lch = (LeatherArmorMeta) this.getItemMeta();
        lch.setColor(color);
        this.setItemMeta(lch);
        return this;
    }

    /**
     * Explain what a click does, at the end of the description.
     *
     * @param actionName end of the sentence "Cliquez pour ...", or a whole sentence if it starts with a color
     * @return this object
     */
    public CustomItemStack setLoreAction(String actionName) {
        if (actionName.startsWith("§")) {
            this.addLineToLore(null, actionName);
        } else {
            this.addLineToLore(null, "§6§l» §eCliquez pour " + actionName + " !");
        }
        return this;
    }

    /**
     * Change the number of items.
     *
     * @param amount new number
     * @return this object
     */
    public CustomItemStack setCustomAmount(int amount) {
        this.setAmount(amount);
        return this;
    }

    /**
     * Change the former variant of the material.
     *
     * @param data new variant
     * @return this object
     */
    public CustomItemStack setData(byte data) {
        MaterialData materialData = this.getData();
        materialData.setData(data);
        this.setData(materialData);
        return this;
    }

    /**
     * Make the item shine.
     *
     * @param enabled true to make it shine. False changes nothing
     * @return this object
     */
    public CustomItemStack setGlow(boolean enabled) {
        if (enabled) {
            this.setGlow();
        }
        return this;
    }

    /**
     * Make the item shine.
     *
     * @return this object
     */
    public CustomItemStack setGlow() {
        this.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 0);
        ItemMeta meta = this.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        this.setItemMeta(meta);
        return this;
    }

    /**
     * Do something when a player clicks on the item.
     *
     * @param action action which receives the button of the mouse
     * @return this object
     */
    public CustomItemStack setAction(ItemAction action) {
        this.action = action;
        return this;
    }

    /**
     * Do something when a player clicks on the item.
     *
     * @param simpleAction action to run
     * @return this object
     */
    public CustomItemStack setAction(ItemSimpleAction simpleAction) {
        this.simpleAction = simpleAction;
        return this;
    }

    /**
     * Add an enchantment, even if it is not made for this material.
     *
     * @param enchantment enchantment to add
     * @param level level of the enchantment
     * @return this object
     */
    public CustomItemStack addCustomEnchantment(Enchantment enchantment, int level) {
        super.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    /**
     * Add lines at the end of the description.
     *
     * @param lines lines to add. A null line is empty
     */
    public void addLineToLore(String... lines) {
        ItemMeta meta = this.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }
        int i = -1;
        for (String line : lines) {
            ++i;
            if (i == 0 && line == null && !hasAlreadyLore()) {
                continue;
            }
            lore.add(line == null ? "" : line);
        }
        meta.setLore(lore);
        this.setItemMeta(meta);
    }

    private boolean hasAlreadyLore() {
        ItemMeta meta = this.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        return lore != null && lore.size() > 0;
    }

    /**
     * Change the texture, drawn by the resource pack.
     *
     * @param model number of the texture
     * @return this object
     */
    public CustomItemStack setTexture(int model) {
        ItemMeta itemMeta = this.getItemMeta();
        itemMeta.setCustomModelData(model);
        this.setItemMeta(itemMeta);

        return this;
    }

    /** {@return the action which receives the button of the mouse, or null} */
    public ItemAction getAction() {
        return action;
    }

    /** {@return the action, or null} */
    public ItemSimpleAction getSimpleAction() {
        return simpleAction;
    }

    /**
     * Change the action.
     *
     * @param simpleAction action to run on a click, or null
     */
    public void setSimpleAction(ItemSimpleAction simpleAction) {
        this.simpleAction = simpleAction;
    }

    /** {@return the action when the item is held in the hand, or null} */
    public ItemInteract getInteractAction() {
        return interactAction;
    }

    /**
     * Do something when a player uses the item in his hand.
     *
     * @param interactAction action to run
     * @return this object
     */
    public CustomItemStack setInteractAction(ItemInteract interactAction) {
        this.interactAction = interactAction;

        return this;
    }

    /**
     * Adds a {@link Pattern} to the {@link ItemStack}.
     *
     * @param pattern the pattern to add
     * @return this builder for chaining
     * @since 1.3.1
     */
    public CustomItemStack pattern(Pattern pattern) {
        final BannerMeta meta = (BannerMeta) getItemMeta();
        meta.addPattern(pattern);
        setItemMeta(meta);
        return this;
    }

    /**
     * Sets {@link Pattern}s to the {@link ItemStack}.
     *
     * @param list the pattern list to set
     * @return this builder for chaining
     * @since 1.3.1
     */
    public CustomItemStack setPatterns(List<Pattern> list) {
        final BannerMeta meta = (BannerMeta) getItemMeta();
        meta.setPatterns(list);
        setItemMeta(meta);
        return this;
    }

    /**
     * Clears the list of {@link Pattern}s of the {@link ItemStack}.
     *
     * @return this builder for chaining
     * @since 1.3.1
     */
    public CustomItemStack clearPatterns() {
        final BannerMeta meta = (BannerMeta) getItemMeta();
        meta.setPatterns(new ArrayList<Pattern>());
        setItemMeta(meta);
        return this;
    }
}

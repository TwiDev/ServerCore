/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.inventory;

import eu.snk.api.ui.CustomGUI;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Inventory whose items do something when the player clicks on them.
 *
 * <p>The clicks are received by the Bukkit listener of SNK Core, which finds the item and runs its action.
 */
public class InteractInventory implements InventoryHolder {
    private Map<Integer, CustomItemStack> items = new HashMap<>();

    static InteractInventory createInventory(int size, String name) {
        return new InteractInventory(size, name);
    }

    private CustomGUI parent = null;
    private final int size;
    private final String title;

    private boolean refresh = false, fullRefresh = true;

    /**
     * Create an empty inventory.
     *
     * @param size number of slots, a multiple of 9
     * @param title text displayed at the top
     */
    public InteractInventory(int size, String title) {
        this.size = size;
        this.title = title;
    }

    /** {@return the menu which created this inventory, or null} */
    public CustomGUI getParent() {
        return parent;
    }

    /**
     * Link this inventory to a menu.
     *
     * @param parent menu which created it
     */
    public void setParent(CustomGUI parent) {
        this.parent = parent;
    }

    /** {@return if the inventory is updated while it is open} */
    public boolean isRefresh() {
        return refresh;
    }

    /**
     * Choose if the inventory is updated while it is open.
     *
     * @param refresh true to update it
     */
    public void setRefresh(boolean refresh) {
        this.refresh = refresh;
    }

    /**
     * Fill every slot.
     *
     * @param material material of the items
     */
    public void setBackground(Material material) {
        setBackground(new ItemStack(material));
    }

    /**
     * Fill every slot.
     *
     * @param itemStack item to copy
     */
    public void setBackground(ItemStack itemStack) {
        for (int i = 0; i < size; i++) {
            setItem(i, itemStack);
        }
    }

    /** {@return if every item is replaced at each update} */
    public boolean isFullRefresh() {
        return fullRefresh;
    }

    /**
     * Choose if every item is replaced at each update.
     *
     * @param fullRefresh true to replace every item
     */
    public void setFullRefresh(boolean fullRefresh) {
        this.fullRefresh = fullRefresh;
    }

    /**
     * Place an item without action.
     *
     * @param slot number of the slot, from 0
     * @param item item to place
     */
    public void setItem(int slot, ItemStack item) {
        items.put(slot, new CustomItemStack(item));
    }
    /**
     * Place an item.
     *
     * @param slot number of the slot, from 0
     * @param item item to place, with its action
     */
    public void setItem(int slot, CustomItemStack item) {
        items.put(slot, item);
    }

    /**
     * Add an item without action after the others.
     *
     * @param item item to add
     */
    public void addItem(ItemStack item) {
        addItem(new CustomItemStack(item));
    }

    /**
     * Add an item after the others.
     *
     * @param item item to add, with its action
     */
    public void addItem(CustomItemStack item) {
        items.put(items.size() + 1, item);
    }

    /** Remove every item. */
    public void clearItems() {
        items.clear();
    }

    /**
     * Read an item.
     *
     * @param slot number of the slot, from 0
     * @return the item, or null
     */
    public CustomItemStack getItem(int slot) {
        return items.get(slot);
    }

    /** {@return the number of slots} */
    public int getSize() {
        return this.size;
    }

    /** {@return the text displayed at the top} */
    public String getTitle() {
        return this.title;
    }

    /**
     * Copy the items of a Bukkit inventory.
     *
     * @param inventory inventory to copy
     */
    public void setInventory(Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            this.setItem(i, new CustomItemStack(inventory.getItem(i)));
        }
    }

    /**
     * Use the items of another inventory.
     *
     * @param inventory inventory to use
     */
    public void setInventory(InteractInventory inventory) {
        items = inventory.getItems();
    }

    /** {@return the items, by slot} */
    public Map<Integer, CustomItemStack> getItems() {
        return items;
    }

    @Override
    public Inventory getInventory() {
        Inventory inventory = Bukkit.createInventory(this, this.size, this.title);

        for (Map.Entry<Integer, CustomItemStack> entry : this.items.entrySet()) {
            inventory.setItem(entry.getKey(), entry.getValue());
        }

        return inventory;
    }
}

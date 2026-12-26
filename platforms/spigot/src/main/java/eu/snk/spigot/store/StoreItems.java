/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store;

import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.util.SkullCreator;

/** Icons of the store. */
public final class StoreItems {
    /** Home page. */
    public static final CustomItemStack HOME_ITEM = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/7e3deb57eaa2f4d403ad57283ce8b41805ee5b6de912ee2b4ea736a9d1f465a7"));
    /** Category of the chests. */
    public static final CustomItemStack BROWN_CHEST = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/cc1b2f592cfc8d372dcf5fd44eed69dddc64601d7846d72619f70511d8043a89"));
    /** Colossal chest. */
    public static final CustomItemStack RED_CHEST = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/d4675158c0767ee508c52d52426cef3a2c2b29b7e487c92953a3823f561d06af"));
    /** Bestial chest. */
    public static final CustomItemStack CYAN_CHEST = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/8e4ebefefa8cb3c5860ac8412659e123ba154d4b7096c3b123c0d1fca63c9799"));
    /** Original chest. */
    public static final CustomItemStack BLACK_CHEST = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/6f568dd80820657554f9b45db031d22cd9b7d161c1982773b1b35854c9939824"));
    /** Titan Coins. */
    public static final CustomItemStack COINS = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/201637d3de11451a7d42924b02b684bd504e03ca4d41670c92b54c2a30c887f"));
    /** Pack of chests. */
    public static final CustomItemStack GILDED_ITEM = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/6e6fca67b37f9b65d953afcb99b7e3b6faf0f4d7d39c9e7f834e3138bebabd4"));
    /** Chests offered with the ranks. */
    public static final CustomItemStack CLAIM_ITEM = new CustomItemStack(SkullCreator.itemFromUrl(
            "http://textures.minecraft.net/texture/844498a0fe278956e3d04135ef4b1343d0548a7e208c61b1fb6f3b4dbc240da8"));

    private StoreItems() {}
}

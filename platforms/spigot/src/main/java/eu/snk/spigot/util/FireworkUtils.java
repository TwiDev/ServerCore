/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.util;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.Random;

/** Launches fireworks. */
public final class FireworkUtils {
    private static final Color[] COLORS = {Color.AQUA, Color.BLACK, Color.BLUE, Color.FUCHSIA, Color.GRAY, Color.GREEN, Color.LIME,
            Color.MAROON, Color.NAVY, Color.OLIVE, Color.ORANGE, Color.PURPLE, Color.RED, Color.SILVER, Color.TEAL, Color.WHITE,
            Color.YELLOW};

    private static final Random RANDOM = new Random();

    private FireworkUtils() {}

    /**
     * Launch a firework of a random color.
     *
     * @param player player who launches it
     */
    public static void spawnFirework(Player player) {
        spawnFirework(player.getLocation());
    }

    /**
     * Spawn a firework with random colors.
     *
     * @param location place of the firework
     */
    public static void spawnFirework(Location location) {
        spawnFirework(location, createEffect().withColor(randomColor()).withFade(randomColor()).build());
    }

    /**
     * Launch a firework.
     *
     * @param location place of the firework
     * @param color color of the firework
     */
    public static void spawnFirework(Location location, Color color) {
        spawnFirework(location, createEffect().withColor(color).build());
    }

    private static FireworkEffect.Builder createEffect() {
        return FireworkEffect.builder()
                .flicker(RANDOM.nextBoolean())
                .trail(RANDOM.nextBoolean())
                .with(RANDOM.nextBoolean() ? FireworkEffect.Type.BALL : FireworkEffect.Type.BALL_LARGE);
    }

    private static Color randomColor() {
        return COLORS[RANDOM.nextInt(COLORS.length)];
    }

    private static void spawnFirework(Location location, FireworkEffect effect) {
        Firework firework = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);

        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(effect);
        meta.setPower(0);
        firework.setFireworkMeta(meta);
    }
}

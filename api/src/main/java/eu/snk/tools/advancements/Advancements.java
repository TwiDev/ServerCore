/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.tools.advancements;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

/** Shows a notification in the corner of the screen, with an advancement created for the occasion. */
public class Advancements {
    private final JavaPlugin plugin;

    /** Last created object. */
    public static Advancements instance;

    /**
     * Prepare the notifications.
     *
     * @param plugin plugin which shows them
     */
    public Advancements(JavaPlugin plugin) {
        instance = this;
        this.plugin = plugin;
    }

    /** {@return the plugin which shows the notifications} */
    public JavaPlugin getPlugin() {
        return plugin;
    }

    /** {@return the last created object} */
    public static Advancements getInstance() {
        return instance;
    }

    /**
     * Show a notification.
     *
     * @param title title
     * @param description text below the title
     * @param material material of the icon
     * @param player players who see it
     */
    public void send(String title, String description, String material, Player... player) {
        AdvancementAPI.AdvancementAPIBuilder builder =
                AdvancementAPI.builder(new NamespacedKey(plugin, "story/" + UUID.randomUUID().toString()))
                        .frame(FrameType.CHALLENGE)
                        .icon(material)
                        .title(title)
                        .description(description)
                        .announce(true)
                        .background("minecraft:textures/blocks/bedrock.png");
        AdvancementAPI advancement = builder.build();

        advancement.show(plugin, player);
    }
}

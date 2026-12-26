/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.util;

import eu.snk.spigot.CoreSpigot;
import eu.snk.tools.advancements.AdvancementAPI;
import eu.snk.tools.advancements.FrameType;
import eu.snk.tools.advancements.Trigger;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Toast notifications shown in the corner of the screen.
 */
public final class Toasts {
    private Toasts() {}

    /**
     * Show a notification in the corner of the screen.
     *
     * @param player player who sees the notification
     * @param icon Minecraft id of the item shown in the notification
     * @param title first line
     * @param description second line
     */
    public static void send(Player player, String icon, String title, String description) {
        AdvancementAPI.builder(new NamespacedKey(CoreSpigot.getInstance(), "story/" + UUID.randomUUID()))
                .frame(FrameType.TASK)
                .toast(true)
                .hidden(false)
                .counter(1)
                .trigger(Trigger.builder(Trigger.TriggerType.IMPOSSIBLE, "minecraft:impossible"))
                .icon(icon)
                .title(title)
                .description(description)
                .announce(true)
                .background("minecraft:textures/blocks/bedrock.png")
                .build()
                .show(CoreSpigot.getInstance(), player);
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.commands.moderator;

import com.google.gson.Gson;
import eu.snk.api.SnkAPI;
import eu.snk.api.commands.builder.CommandBuilder;
import eu.snk.api.commands.builder.CommandInfo;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.common.players.ProfileData;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.utils.STPRequest;
import eu.snk.spigot.moderator.ModeratorModManager;
import eu.snk.spigot.sync.ArmorData;
import eu.snk.spigot.sync.InventoryData;
import eu.snk.spigot.sync.InventoryRequestMessage;
import eu.snk.spigot.sync.InventorySendMessage;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;

/** {@code /mod}: enables or disables the moderation mode. The inventory of the moderator is saved in the meantime. */
@CommandInfo(name = "mod", permission = 500, cooldown = 0L)
public class ModCommand extends CommandBuilder {
    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command
     */
    public ModCommand(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void execute(CommandSender commandSender, Command command, String s, String[] strings) {
        Player player = (Player) commandSender;
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(snkPlayer);

        if (moderator == null) {
            TextComponentBuilder.createTextComponent(Lang.get("command.prefix"))
                    .appendNewComponentBuilder(Lang.get("command.no-permission-staff"))
                    .setColor(ChatColor.RED)
                    .sendTo(player.getName());
            return;
        }

        if (strings.length >= 1) {
            if (strings[0].equals("cible")) {
                moderator.setCible("none");
                player.sendMessage(Lang.get("moderation.target-reset"));
            } else if (strings[0].equals("stp") && strings.length == 2) {
                Redis.publishJson(RedisTopics.STP, new STPRequest(player.getName(), strings[1]));
            }
            return;
        }

        // The inventory is only saved on the game servers, where a profile is selected
        boolean hasInventory = SnkAPI.get().getServer().getServerType() == SnkServerType.MAIN && snkPlayer.hasProfileLoaded();

        if (moderator.isModeratorMod()) {
            ModeratorModManager.disableMod(snkPlayer, moderator, player);
            if (hasInventory) requestInventory(snkPlayer, player);
        } else {
            if (hasInventory) saveInventory(snkPlayer, player);
            ModeratorModManager.enableMod(snkPlayer, moderator, player);
        }
    }

    private void requestInventory(SnkPlayer snkPlayer, Player player) {
        player.getInventory().clear();

        String profileName = snkPlayer.getProfileName();
        if (profileName == null || profileName.equals(ProfileData.MODERATOR_PROFILE)) return;

        player.sendMessage(Lang.get("moderation.inventory-restored"));
        Redis.publishJson(RedisTopics.INVENTORY_REQUEST,
                new InventoryRequestMessage(snkPlayer.getUUID(), snkPlayer.getProfileUUID(), player.getName(), 1));
    }

    private void saveInventory(SnkPlayer snkPlayer, Player player) {
        player.sendMessage(Lang.get("moderation.inventory-saved"));

        HashMap<Integer, String> items = new HashMap<>();
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            items.put(i, itemTo64(player.getInventory().getItem(i)));
        }

        Gson gson = new Gson();
        Redis.publishJson(RedisTopics.INVENTORY_SEND,
                new InventorySendMessage(snkPlayer.getUUID(), snkPlayer.getProfileUUID(), snkPlayer.getName(),
                        gson.toJson(new InventoryData(items)), gson.toJson(new ArmorData()), 3));
    }

    /**
     * Convert an item to text.
     *
     * @param stack item to convert
     * @return the item in Base64
     */
    public static String itemTo64(ItemStack stack) throws IllegalStateException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {
            dataOutput.writeObject(stack);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save item stack.", e);
        }

        return Base64Coder.encodeLines(outputStream.toByteArray());
    }

    /**
     * Read an item converted by {@link #itemTo64(ItemStack)}.
     *
     * @param data item in Base64
     * @return the item
     * @throws IOException if the text does not contain an item
     */
    public static ItemStack itemFrom64(String data) throws IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));

        try (BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {
            return (ItemStack) dataInput.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Unable to decode class type.", e);
        }
    }
}

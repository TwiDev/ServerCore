/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot.utils;

import java.util.logging.Logger;
import java.util.logging.Level;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import eu.snk.api.utils.CustomItemStack;
import net.minecraft.network.protocol.game.PacketPlayOutPlayerInfo;
import net.minecraft.network.protocol.game.PacketPlayOutRespawn;
import net.minecraft.server.level.EntityPlayer;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.libs.org.apache.commons.codec.binary.Base64;
import org.bukkit.craftbukkit.v1_17_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.UUID;
import javax.imageio.ImageIO;

/** Finds and applies the skins. They come from Mojang and from the MineSkin gallery. */
public final class SkinUtils {
    private static final Logger LOGGER = Logger.getLogger(SkinUtils.class.getSimpleName());

    /** Address of a texture, from its id. */
    public static final String SKIN_URL = "http://textures.minecraft.net/texture/%s";

    private static final String MINESKIN_URL = "https://api.mineskin.org/get/";

    /** Default skin, used when the skin of a player cannot be found. */
    public static final Property STEVE_SKIN = new Property("textures",
            "ewogICJ0aW1lc3RhbXAiIDogMTcxNDA2OTM0NTc5NywKICAicHJvZmlsZUlkIiA6ICI1NDk0NmY4NDZlZGI0NjA0YTY3ZDYyNTIyZWE3YTMzOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJicmlnZ2xlczMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2ZiNzIxM2I3MjRjNmJiOTE2M2UwMzE3OTE3ODhkZDQ3OTI0MzZiNGNkMGNlN2EyODU0ZjdlZjIzMTc4MWEiCiAgICB9CiAgfQp9",
            "PYOSxKK9pofOM2xdw9HiYhMKLg+GtNh3Esj6sH/9jqgxpL08sY2DawA3FFoC97kmFfX4RbEm96Ttg2w6A08v0EI/M0nKl4t5oxf10PdspiWT9fcEYMQztNQI0OYQbAakLEtUwZ7g7wRZwhTo+As/RfPomeh3ImrgUKMei1kYgWg9cwIyIRFqLSVyX53Ti/NuXWxEYvyGjx6b82UgBHmE24MOpoWkV/wKMyYu+i0LIoU72wROdXeSbQkjqXYzBOvROlnFwOpAKGLfCG4p8FBgdhvxo6Cu1pgMD9DMuLa3EcZz0v+wLbrKIbKwWseI2sRqSdNMSos3A7lfS5Q4nqMlF/eusWpPzmvve5K3hfXtf+7BllFxCYhHliAVVqCN1MgzU5R1RHe0yByT5BaVWvno0sfLytd/7mmI6e7EVRid6GyCuL0bKqq+4egX4k9Ykh28gtVDr3qRcaQFFMlQwKEQNP+N+9FJLXLwSij34gKzt1A03M4//e9snZpv3t9HPUGQte3jtPcaTvwBjwTBQ7Vz47AX927Ly0qLUb9W0MQzRBK8tSBDJAMR3cXrjHyHo5bvVPaNfXuwoclBdvBSy+0DrnSP4OaKWKWi8KJDkrbgWKwiKj8vl1znosrCG5j5zD70nd2vcnsszgYIDFiyWiRDClKo8qDENdKdl5mKCWe+gk4=");

    private static final Random random = new Random();

    private SkinUtils() {}

    /**
     * Get the skin of a premium player from the Mojang API.
     *
     * @param uuid unique id of the premium player
     * @return the skin, or null if it cannot be found
     */
    public static Property getOriginalSkin(UUID uuid) {
        try {
            JSONObject profile = readJson(
                    "https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.toString().replace("-", "") + "?unsigned=false");
            if (profile == null) return null;

            JSONObject property = (JSONObject) ((JSONArray) profile.get("properties")).get(0);
            return new Property("textures", property.get("value").toString(), property.get("signature").toString());
        } catch (IOException | ParseException e) {
            LOGGER.log(Level.WARNING, "Unable to read the skin of " + uuid, e);
            return null;
        }
    }

    /**
     * Get a random skin from the MineSkin gallery.
     *
     * @return the skin, or null if the API does not answer
     */
    public static Skin getRandomSkin() {
        try {
            JSONObject selectedSkin = getRandomSkinInfo();
            if (selectedSkin == null) return null;

            JSONObject skin = readJson(MINESKIN_URL + "uuid/" + selectedSkin.get("uuid"));
            if (skin == null) return null;

            JSONObject texture = (JSONObject) ((JSONObject) skin.get("data")).get("texture");
            Property property = new Property("textures", texture.get("value").toString(), texture.get("signature").toString());

            return new Skin(property, selectedSkin.get("url").toString());
        } catch (ParseException | IOException e) {
            return null;
        }
    }

    /** {@return the address of a random texture, or null if the gallery does not answer} */
    public static String getRandomSkinUrl() {
        try {
            JSONObject selectedSkin = getRandomSkinInfo();

            return selectedSkin != null ? selectedSkin.get("url").toString() : null;
        } catch (ParseException | IOException e) {
            return null;
        }
    }

    private static JSONObject getRandomSkinInfo() throws IOException, ParseException {
        JSONObject page = readJson(MINESKIN_URL + "list/" + random.nextInt(100));
        if (page == null) return null;

        JSONArray skins = (JSONArray) page.get("skins");
        return (JSONObject) skins.get(random.nextInt(skins.size()));
    }

    private static JSONObject readJson(String url) throws IOException, ParseException {
        String json = IOUtils.toString(new URL(url), StandardCharsets.UTF_8);

        return json.isEmpty() ? null : (JSONObject) JSONValue.parseWithException(json);
    }

    /**
     * Change the skin of an online player. The player is respawned to see his own skin,
     * then hidden and shown again to the other players.
     *
     * @param player player who changes his skin
     * @param skin new skin
     */
    public static void applySkin(Player player, Property skin) {
        EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();
        // The previous texture must be removed: a profile can contain several values for the same key
        entityPlayer.getProfile().getProperties().removeAll("textures");
        entityPlayer.getProfile().getProperties().put("textures", new Property("textures", skin.getValue(), skin.getSignature()));

        Location location = player.getLocation();

        // Obfuscated fields of Minecraft 1.17: b = player connection, d = game mode manager
        entityPlayer.b.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.e, entityPlayer)); // Remove
        entityPlayer.b.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.a, entityPlayer)); // Add
        entityPlayer.b.sendPacket(
                new PacketPlayOutRespawn(entityPlayer.getWorld().getDimensionManager(), entityPlayer.getWorld().getDimensionKey(),
                        player.getWorld().getSeed(), entityPlayer.d.getGameMode(), entityPlayer.d.getGameMode(), false, false, true));

        player.teleport(location);
        player.updateInventory();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer == player) continue;

            onlinePlayer.hidePlayer(player);
            onlinePlayer.showPlayer(player);
        }
    }

    /**
     * Create a head with a texture.
     *
     * @param url address of the texture. The head has no texture if it is empty
     * @return the head
     */
    public static CustomItemStack getSkull(String url) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (url.isEmpty()) return new CustomItemStack(head);

        byte[] encodedData = Base64.encodeBase64(String.format("{textures:{SKIN:{url:\"%s\"}}}", url).getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(UUID.randomUUID(), null);
        profile.getProperties().put("textures", new Property("textures", new String(encodedData, StandardCharsets.UTF_8)));

        SkullMeta headMeta = (SkullMeta) head.getItemMeta();
        try {
            Field profileField = headMeta.getClass().getDeclaredField("profile");
            profileField.setAccessible(true);
            profileField.set(headMeta, profile);
        } catch (IllegalArgumentException | ReflectiveOperationException e) {
            LOGGER.log(Level.WARNING, "Unable to change the texture of a head", e);
        }
        head.setItemMeta(headMeta);

        return new CustomItemStack(head);
    }

    /**
     * Read the address of a texture.
     *
     * @param base64 value of the texture, given by Mojang
     * @return the address, or null if the value is not valid
     */
    public static String getUrlFromBase64(String base64) {
        try {
            JSONObject json = (JSONObject) new JSONParser().parse(new String(Base64.decodeBase64(base64), StandardCharsets.UTF_8));
            JSONObject textures = (JSONObject) json.get("textures");
            JSONObject skin = (JSONObject) textures.get("SKIN");

            return (String) skin.get("url");
        } catch (ParseException e) {
            LOGGER.log(Level.WARNING, "Unable to read a texture", e);
            return null;
        }
    }

    /**
     * Download a picture.
     *
     * @param url address of the picture
     * @return the picture, or null if it cannot be downloaded
     */
    public static BufferedImage getImage(String url) {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.11 (KHTML, like Gecko) Chrome/23.0.1271.95 Safari/537.11");

            try (InputStream inputStream = connection.getInputStream()) {
                return ImageIO.read(inputStream);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Unable to download " + url, e);
            return null;
        }
    }

    /** Skin which can be saved in the database. */
    public static class Skin {
        /** Separator between the value, the signature and the texture id in the database. */
        private static final String SEPARATOR = "£";

        private final Property property;

        /** Id of the texture, at the end of its url. */
        private final String base;

        /**
         * Create a skin.
         *
         * @param property value and signature of the texture
         * @param url address of the texture
         */
        public Skin(Property property, String url) {
            this.property = property;
            this.base = url.replace("http://textures.minecraft.net/texture/", "");
        }

        /**
         * Read a skin saved with {@link #toRawString()}.
         *
         * @param raw saved text
         * @return the skin
         */
        public static Skin fromRawString(String raw) {
            String[] parts = raw.split(SEPARATOR);

            return new Skin(new Property("textures", parts[0], parts[1]), parts[2]);
        }

        /** {@return the value and the signature of the texture} */
        public Property getProperty() {
            return property;
        }

        /** {@return the id of the texture} */
        public String getBase() {
            return base;
        }

        /** {@return the address of the texture} */
        public String getUrl() {
            return String.format(SKIN_URL, base);
        }

        /** {@return the skin in one text, to save it in the database} */
        public String toRawString() {
            return this.property.getValue() + SEPARATOR + this.property.getSignature() + SEPARATOR + this.base;
        }
    }
}

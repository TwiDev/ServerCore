/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot.inventories;

import com.mojang.authlib.properties.Property;
import de.rapha149.signgui.SignGUI;
import de.rapha149.signgui.SignGUIAction;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkNameablePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.modules.nameable.spigot.NameableSpigot;
import eu.snk.modules.nameable.spigot.utils.SkinUtils;
import eu.snk.modules.nameable.utils.NameGenerator;
import eu.snk.spigot.util.MessageUtils;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Menu where the player chooses his nickname, his rank and his skin, then enables them. */
public class NicknameInventory extends CustomGUI {
    private static final List<RankList> NICKNAME_RANKS = Arrays.asList(RankList.PLAYER, RankList.PREMIUM, RankList.BETA, RankList.GUIDE);

    private static final int MAX_GENERATIONS = 15;

    /** Create the menu. */
    public NicknameInventory() {
        super(5, Lang.get("nickname.menu.title"));
    }

    @Override
    protected void buildGui(SnkPlayer snkPlayer, InteractInventory inventory) {
        SnkNameablePlayer nameablePlayer = snkPlayer.getNameablePlayer();
        if (nameablePlayer == null || !nameablePlayer.exists()) return;

        CustomItemStack pane = new CustomItemStack(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, pane);
        }

        if (snkPlayer.isNickEnabled()) {
            inventory.setItem(22, createDisableIcon(snkPlayer, nameablePlayer));
            return;
        }

        inventory.setItem(11, createRankIcon(nameablePlayer));
        inventory.setItem(13, createNicknameIcon(nameablePlayer));
        inventory.setItem(15, createSkinIcon(nameablePlayer));
        inventory.setItem(31, createEnableIcon(snkPlayer, nameablePlayer));

        // TODO: add a skin selector (default skin / random skin / selected skin)
        // TODO: check that a nickname is selected before enabling it
    }

    private static void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(NameableSpigot.getInstance(), runnable);
    }

    private static void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(NameableSpigot.getInstance(), runnable);
    }

    private static void refresh(Player player) {
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
        new NicknameInventory().openGui(player);
    }

    private static CustomItemStack createDisableIcon(SnkPlayer snkPlayer, SnkNameablePlayer nameablePlayer) {
        return new CustomItemStack(Material.FIREWORK_STAR)
                .setName(Lang.get("nickname.menu.disable.name"))
                .setLore(Lang.get("nickname.menu.disable.description", "nickname", nameablePlayer.getNickname()))
                .setAction(player -> disableNickname(player, snkPlayer, nameablePlayer));
    }

    private static void disableNickname(Player player, SnkPlayer snkPlayer, SnkNameablePlayer nameablePlayer) {
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1, 1);
        MessageUtils.sendParagraphMessage(player, Lang.get("nickname.title"), Lang.get("nickname.disabled.subtitle"), null,
                Lang.get("nickname.disabled.line-1"), Lang.get("nickname.disabled.line-2"));

        snkPlayer.disableNick();
        player.setDisplayName(Lang.get("nickname.player-name", "rank", snkPlayer.getRank().getPrefix(), "player", player.getName()));
        player.setPlayerListName(Lang.get("nickname.player-name", "rank", snkPlayer.getRank().getPrefix(), "player", player.getName()));
        publishNickUpdate(nameablePlayer);

        runAsync(() -> {
            Property originalSkin = SkinUtils.getOriginalSkin(snkPlayer.getUUID());
            Property skin = originalSkin != null ? originalSkin : SkinUtils.STEVE_SKIN;

            runSync(() -> SkinUtils.applySkin(player, skin));
        });
    }

    private static CustomItemStack createRankIcon(SnkNameablePlayer nameablePlayer) {
        long currentPower = nameablePlayer.getNicknamePower();

        StringBuilder ranks = new StringBuilder();
        for (RankList rank : NICKNAME_RANKS) {
            ranks.append(Lang.get("nickname.menu.rank.line"))
                    .append(rank.getPrefix())
                    .append(currentPower == rank.getPower() ? Lang.get("nickname.menu.rank.selected") : "")
                    .append("\n");
        }

        return new CustomItemStack(Material.NAME_TAG)
                .setName(Lang.get("nickname.menu.rank.name"))
                .setLore(Lang.get("nickname.menu.rank.description", "ranks", ranks))
                .setAction(player -> {
                    nameablePlayer.setNicknamePower(getNextRank(currentPower).getPower());
                    refresh(player);
                });
    }

    private static RankList getNextRank(long currentPower) {
        for (int i = 0; i < NICKNAME_RANKS.size(); i++) {
            if (NICKNAME_RANKS.get(i).getPower() == currentPower) {
                return NICKNAME_RANKS.get((i + 1) % NICKNAME_RANKS.size());
            }
        }

        return NICKNAME_RANKS.get(0);
    }

    private static CustomItemStack createNicknameIcon(SnkNameablePlayer nameablePlayer) {
        String nickname = nameablePlayer.getNickname().equals("none") ? Lang.get("nickname.menu.name.none") : nameablePlayer.getNickname();

        return new CustomItemStack(Material.OAK_SIGN)
                .setName(Lang.get("nickname.menu.name.name"))
                .setLore(Lang.get("nickname.menu.name.description", "nickname", nickname))
                .setAction((player, clickType) -> {
                    if (clickType == ClickType.MIDDLE) {
                        generateNickname(player, nameablePlayer);
                    } else {
                        askNickname(player, nameablePlayer);
                    }
                });
    }

    private static void generateNickname(Player player, SnkNameablePlayer nameablePlayer) {
        if (player.hasCooldown(Material.OAK_SIGN)) return;
        player.setCooldown(Material.OAK_SIGN, 2 * 20);

        runAsync(() -> {
            String name;
            int iterations = 0;
            do {
                name = NameGenerator.generateName();
                iterations++;
            } while (!NameableSpigot.getInstance().isValidNickname(name) && iterations < MAX_GENERATIONS);

            nameablePlayer.setNickname(name);
            runSync(() -> refresh(player));
        });
    }

    private static void askNickname(Player player, SnkNameablePlayer nameablePlayer) {
        SignGUI.builder()
                .setLines(null, "^^^^^^^^^^", Lang.get("sign.new-name-1"), Lang.get("sign.new-name-2"))
                .setType(Material.OAK_SIGN)
                .setHandler((p, result) -> {
                    String line = result.getLine(0);

                    if (line == null || line.isEmpty()) {
                        nameablePlayer.clearNickname();
                    } else if (NameableSpigot.getInstance().isValidNickname(line)) {
                        nameablePlayer.setNickname(line);
                    } else {
                        player.sendMessage(Lang.get("nickname.already-used"));
                        nameablePlayer.clearNickname();
                    }

                    return Collections.singletonList(SignGUIAction.runSync(NameableSpigot.getInstance(), () -> {
                        if (player.isOnline()) new NicknameInventory().openGui(player);
                    }));
                })
                .build()
                .open(player);
    }

    private static CustomItemStack createSkinIcon(SnkNameablePlayer nameablePlayer) {
        String rawSkin = nameablePlayer.getNicknameRawSkin();
        CustomItemStack icon = rawSkin.equals("none") ? new CustomItemStack(Material.PLAYER_HEAD)
                                                      : SkinUtils.getSkull(SkinUtils.Skin.fromRawString(rawSkin).getUrl());

        return icon.setName(Lang.get("nickname.menu.skin.name"))
                .setLore(Lang.get("nickname.menu.skin.description"))
                .setAction((player, clickType) -> {
                    if (player.hasCooldown(Material.PLAYER_HEAD)) return;
                    player.setCooldown(Material.PLAYER_HEAD, 50);

                    // TODO: open the skin selector with a right click
                    if (clickType != ClickType.RIGHT) generateSkin(player, nameablePlayer);
                });
    }

    private static void generateSkin(Player player, SnkNameablePlayer nameablePlayer) {
        runAsync(() -> {
            SkinUtils.Skin skin = SkinUtils.getRandomSkin();
            if (skin == null) {
                player.sendMessage(Lang.get("nickname.error"));
                return;
            }

            if (nameablePlayer.exists() && player.isOnline()) {
                nameablePlayer.setNicknameRawSkin(skin.toRawString());
                runSync(() -> refresh(player));
            }
        });
    }

    private static CustomItemStack createEnableIcon(SnkPlayer snkPlayer, SnkNameablePlayer nameablePlayer) {
        return new CustomItemStack(Material.ENDER_EYE)
                .setName(Lang.get("nickname.menu.enable.name"))
                .setLore(Lang.get("nickname.menu.enable.description"))
                .setAction(player -> {
                    player.closeInventory();
                    player.sendMessage(Lang.get("nickname.generating"));
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 1.0F);

                    runAsync(() -> prepareNickname(player, snkPlayer, nameablePlayer));
                });
    }

    /**
     * Generate the nickname and the skin if the player did not choose them.
     */
    private static void prepareNickname(Player player, SnkPlayer snkPlayer, SnkNameablePlayer nameablePlayer) {
        if (nameablePlayer.getNickname().equals("none")) {
            nameablePlayer.setNickname(NameGenerator.generateName());
        }

        String rawSkin = nameablePlayer.getNicknameRawSkin();
        if (rawSkin.equals("none")) {
            SkinUtils.Skin randomSkin = SkinUtils.getRandomSkin();
            if (randomSkin == null) {
                player.sendMessage(Lang.get("nickname.skin-error"));
                return;
            }

            rawSkin = randomSkin.toRawString();
            nameablePlayer.setNicknameRawSkin(rawSkin);
        }

        SkinUtils.Skin skin = SkinUtils.Skin.fromRawString(rawSkin);
        snkPlayer.enableNick();

        runSync(() -> enableNickname(player, nameablePlayer, skin.getProperty()));
    }

    private static void enableNickname(Player player, SnkNameablePlayer nameablePlayer, Property skin) {
        long nicknamePower = nameablePlayer.getNicknamePower();
        RankList rank = Arrays.stream(RankList.values()).filter(r -> r.getPower() == nicknamePower).findFirst().orElse(null);
        if (rank == null) return;

        String nickname = nameablePlayer.getNickname();
        player.setDisplayName(nickname);
        player.setPlayerListName(Lang.get("nickname.player-name", "rank", rank.getPrefix(), "player", nickname));

        SkinUtils.applySkin(player, skin);
        publishNickUpdate(nameablePlayer);

        MessageUtils.MessageButton[] buttons = {new MessageUtils.MessageButton(Lang.get("nickname.enabled.button"),
                Lang.get("nickname.enabled.button-hover"), new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/nick"))};

        MessageUtils.sendParagraphMessage(player, Lang.get("nickname.title"), Lang.get("nickname.enabled.subtitle"), buttons,
                Lang.get("nickname.enabled.line-1"), Lang.get("nickname.enabled.line-2", "nickname", nickname));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.0F);
    }

    /**
     * Tell every server that the nickname of the player has changed.
     */
    private static void publishNickUpdate(SnkNameablePlayer nameablePlayer) {
        SnkAPI.get().getRedissonDriver().get().getRedissonClient().getTopic("nickUpdate").publish(nameablePlayer.getUUID().toString());
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot.utils;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.PlayerInfoData;
import com.comphenix.protocol.wrappers.WrappedGameProfile;
import com.comphenix.protocol.wrappers.WrappedSignedProperty;
import com.mojang.authlib.properties.Property;
import eu.snk.api.SnkAPI;
import eu.snk.api.players.SnkNameablePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.modules.nameable.spigot.NameableSpigot;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/** Changes the packets sent to the players, so they see the skin of the nickname in the list of the players. */
public class SkinProtocol extends PacketAdapter {
    /**
     * Listen to the packets.
     *
     * @param nameableSpigot plugin which listens
     * @param protocolManager ProtocolLib
     */
    public SkinProtocol(NameableSpigot nameableSpigot, ProtocolManager protocolManager) {
        super(nameableSpigot, ListenerPriority.HIGHEST, PacketType.Play.Server.PLAYER_INFO);

        protocolManager.addPacketListener(this);
    }

    @Override
    public void onPacketReceiving(PacketEvent e) {}

    /**
     * Replace the skin of the nicked players when they are added to the tab list.
     */
    @Override
    public void onPacketSending(PacketEvent e) {
        PacketContainer packet = e.getPacket();
        if (packet.getPlayerInfoAction().getValues().get(0) != EnumWrappers.PlayerInfoAction.ADD_PLAYER) return;
        if (packet.getPlayerInfoDataLists().size() == 0) return;

        List<PlayerInfoData> newData = new ArrayList<>();
        for (PlayerInfoData playerInfoData : packet.getPlayerInfoDataLists().read(0)) {
            newData.add(replaceSkin(playerInfoData));
        }

        packet.getPlayerInfoDataLists().write(0, newData);
    }

    private static PlayerInfoData replaceSkin(PlayerInfoData data) {
        WrappedGameProfile profile = data.getProfile();
        if (profile == null || profile.getUUID() == null) return data;

        Player target = Bukkit.getPlayer(profile.getUUID());
        if (target == null) return data;

        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(target.getName());
        if (snkPlayer == null || !snkPlayer.isNickEnabled()) return data;

        SnkNameablePlayer nameablePlayer = snkPlayer.getNameablePlayer();
        if (nameablePlayer == null || nameablePlayer.getNicknameRawSkin().equals("none")) return data;

        Property skin = SkinUtils.Skin.fromRawString(nameablePlayer.getNicknameRawSkin()).getProperty();
        WrappedGameProfile gameProfile = new WrappedGameProfile(target.getUniqueId(), target.getDisplayName());
        gameProfile.getProperties().put("textures", new WrappedSignedProperty("textures", skin.getValue(), skin.getSignature()));

        return new PlayerInfoData(gameProfile, data.getLatency(), data.getGameMode(), data.getDisplayName());
    }
}

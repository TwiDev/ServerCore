/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot;

import com.comphenix.protocol.ProtocolLibrary;
import eu.snk.api.SnkAPI;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.modules.nameable.spigot.commands.NicknameCommand;
import eu.snk.modules.nameable.spigot.utils.SkinProtocol;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

/** Plugin of the nicknames: the staff can hide behind another name, another rank and another skin. */
public class NameableSpigot extends JavaPlugin {
    /** Running plugin. */
    @Getter private static NameableSpigot instance;

    @Override
    public void onEnable() {
        instance = this;

        new SkinProtocol(this, ProtocolLibrary.getProtocolManager());

        this.getCommand("nick").setExecutor(new NicknameCommand(this));

        super.onEnable();
    }

    /**
     * Check if a nickname can be used.
     *
     * @param nickname nickname to check
     * @return if its format is valid and nobody uses it
     */
    public boolean isValidNickname(String nickname) {
        if (nickname == null || nickname.isEmpty()) return false;

        SnkOfflinePlayer snkOfflinePlayer = SnkAPI.get().getPlayerManager().getOfflinePlayer(nickname);

        if (snkOfflinePlayer != null && snkOfflinePlayer.isExists()) {
            return false;
        }

        return nickname.matches("^\\w{3,16}$");
    }
}

/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players;

import java.util.UUID;

/**
 * Nickname used by a player to hide his identity: another name, another rank and another skin.
 *
 * <p>The value {@code none} means that nothing was chosen.
 */
public interface SnkNameablePlayer {
    /** {@return the unique id of the player} */
    UUID getUUID();

    /** {@return the nickname, or {@code none}} */
    String getNickname();

    /** {@return the skin, with its texture and its signature in the same text, or {@code none}} */
    String getNicknameRawSkin();

    /** {@return the power of the rank displayed with the nickname} */
    long getNicknamePower();

    /** {@return the nicknames used before} */
    String getNicknameHistory();

    /**
     * Change the nickname.
     *
     * @param nickname new nickname
     */
    void setNickname(String nickname);

    /** Remove the nickname. */
    void clearNickname();

    /**
     * Change the rank displayed with the nickname.
     *
     * @param power power of the rank, see {@link eu.snk.api.rank.RankList}
     */
    void setNicknamePower(long power);

    /**
     * Replace the nicknames used before.
     *
     * @param history nicknames, as text
     */
    void setNicknameHistory(String history);

    /**
     * Add a nickname to the history.
     *
     * @param nickname nickname to add
     */
    void addNicknameHistory(String nickname);

    /**
     * Change the skin.
     *
     * @param skin texture and signature, in the same text
     */
    void setNicknameRawSkin(String skin);

    /** Save the nickname and remove it from Redis. Called when the player leaves the network. */
    void clear();

    /** {@return if the nickname is loaded} */
    boolean exists();
}

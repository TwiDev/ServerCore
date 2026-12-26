/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players;

import eu.snk.api.SnkAPI;
import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.rank.RankList;
import eu.snk.api.squad.SquadRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * Player who has already joined the network, connected or not.
 *
 * <p>For a player who is not connected, the data is read from the database. For a connected player, use {@link SnkPlayer}.
 */
public abstract class SnkOfflinePlayer {
    /**
     * Load the player.
     *
     * @param uuid unique id of the player
     */
    public abstract void initPlayer(UUID uuid);

    /**
     * Load the player.
     *
     * @param name name of the player
     */
    public abstract void initPlayer(String name);

    /** {@return the name of the player} */
    public abstract String getName();

    /** {@return if the player is on the network} */
    public abstract boolean isConnected();

    /** Read the sanctions of the player from the database. */
    public abstract void loadSanction();

    /** {@return the money bought in the store (Titan Coins)} */
    public abstract long getSolde();

    /** {@return the money earned in game} */
    public abstract long getCoins();

    /** {@return the name of the squad, or {@code none}} */
    public abstract String getScad();

    /**
     * Change the money bought in the store.
     *
     * @param l new amount
     */
    public abstract void setSolde(long l);

    /**
     * Change the money earned in game.
     *
     * @param l new amount
     */
    public abstract void setCoins(long l);

    /**
     * Change the squad.
     *
     * @param s name of the squad, or {@code none}
     */
    public abstract void setScad(String s);

    /** {@return the power of the rank} */
    public abstract long getPower();

    /**
     * Change the rank.
     *
     * @param l power of the new rank, see {@link RankList}
     */
    public abstract void setPower(long l);

    /** {@return the unique id of the player} */
    public abstract UUID getUUID();

    /** {@return the rank of the player} */
    public abstract RankList getRank();

    /** {@return the timestamp when the rank expires, 0 if it never expires} */
    public abstract long getRankExpiration();

    /**
     * Change the end of the rank.
     *
     * @param l timestamp in milliseconds, 0 if the rank never expires
     */
    public abstract void setRankExpiration(long l);

    /** {@return the requests already sent by the player to join a squad} */
    public abstract List<SquadRequest> getClosedSquadRequest();

    /** {@return the request which is waiting for an answer, or null} */
    public abstract SquadRequest getCurrentSquadRequest();

    /**
     * Change the request which is waiting for an answer.
     *
     * @param squadRequest new request, or null
     */
    public abstract void setSquadRequest(SquadRequest squadRequest);

    /**
     * Accept, refuse or archive a request to join a squad.
     *
     * @param request identifier of the request
     * @param requestState new state
     */
    public abstract void changeSquadRequestState(UUID request, SquadRequest.RequestState requestState);

    /** {@return if the player has already joined the network} */
    public abstract boolean isExists();

    /**
     * Ban the player from the network.
     *
     * @param reason reason shown to the player
     * @param time end timestamp, or {@link Sanction#PERMANENT}
     * @param author moderator who gives the sanction
     * @return the sanction, or null if the player is already banned
     */
    public Sanction.SanctionModel banPlayer(String reason, long time, SnkPlayerModerator author) {
        if (isBan()) return null;

        return createSanction(SanctionType.BAN, reason, time, author);
    }

    /**
     * Prevent the player from using the chat.
     *
     * @param reason reason shown to the player
     * @param time end timestamp, or {@link Sanction#PERMANENT}
     * @param author moderator who gives the sanction
     * @return the sanction, or null if the player is already muted
     */
    public Sanction.SanctionModel mutePlayer(String reason, long time, SnkPlayerModerator author) {
        if (isMute()) return null;

        return createSanction(SanctionType.MUTE, reason, time, author);
    }

    /**
     * Give a warning to the player.
     *
     * @param reason reason shown to the player
     * @param time not used: a warning has no duration
     * @param author moderator who gives the sanction
     * @return the sanction
     */
    public Sanction.SanctionModel warnPlayer(String reason, long time, SnkPlayerModerator author) {
        return createSanction(SanctionType.WARN, reason, Sanction.NO_DURATION, author);
    }

    /**
     * Save a new sanction for this player.
     *
     * @param type sanction type
     * @param reason reason shown to the player
     * @param end end timestamp, {@link Sanction#PERMANENT} or {@link Sanction#NO_DURATION}
     * @param author moderator who gives the sanction
     * @return the created sanction
     */
    protected Sanction.SanctionModel createSanction(SanctionType type, String reason, long end, SnkPlayerModerator author) {
        HashMap<SQLPlaceHolders, Object> values = new HashMap<>();
        values.put(Sanction.SanctionPlaceHolder.TARGET_ID, getUUID().toString());
        values.put(Sanction.SanctionPlaceHolder.AUTHOR_ID, author.getUUID().toString());
        values.put(Sanction.SanctionPlaceHolder.SANCTION_TYPE, type.toString());
        values.put(Sanction.SanctionPlaceHolder.REASON, reason);
        values.put(Sanction.SanctionPlaceHolder.END_TS, Long.toString(end));

        Sanction.SanctionModel sanction =
                new SQLManager<>(SnkAPI.get().getSQLDriver(), Sanction.SanctionModel.class, new SQLPlaceHolder(values)).insert();

        // Refresh the list used by isBan() and isMute()
        loadSanction();

        return sanction;
    }

    /** {@return every sanction of the player, the most recent first} */
    public abstract List<Sanction.SanctionModel> getSanction();

    /**
     * Read the sanctions of one type.
     *
     * @param sanctionType type of sanction
     * @return the sanctions, the most recent first
     */
    public List<Sanction.SanctionModel> getSanction(SanctionType sanctionType) {
        List<Sanction.SanctionModel> corrList = new ArrayList<>();
        for (Sanction.SanctionModel sm : getSanction()) {
            if (sm.getSanctionType().getID() == sanctionType.getID()) corrList.add(sm);
        }
        return corrList;
    }

    /** {@return if the player cannot use the chat} */
    public boolean isMute() {
        return isEffective(getLastSanction(SanctionType.MUTE));
    }

    /** {@return if the player cannot join the network} */
    public boolean isBan() {
        return isEffective(getLastSanction(SanctionType.BAN));
    }

    private static boolean isEffective(Sanction.SanctionModel sanction) {
        return sanction != null && sanction.isEffective();
    }

    /**
     * Read the most recent sanction of one type.
     *
     * @param sanctionType type of sanction
     * @return the sanction, or null
     */
    public abstract Sanction.SanctionModel getLastSanction(SanctionType sanctionType);

    /**
     * Cancel the ban of the player.
     *
     * @param mod moderator who cancels the sanction
     * @return false if the player is not banned
     */
    public boolean unBan(SnkPlayerModerator mod) {
        return cancelSanction(SanctionType.BAN, mod);
    }

    /**
     * Cancel the mute of the player.
     *
     * @param mod moderator who cancels the sanction
     * @return false if the player is not muted
     */
    public boolean unMute(SnkPlayerModerator mod) {
        return cancelSanction(SanctionType.MUTE, mod);
    }

    private boolean cancelSanction(SanctionType type, SnkPlayerModerator mod) {
        Sanction.SanctionModel sanction = getLastSanction(type);
        if (!isEffective(sanction)) return false;

        sanction.setCanceller(mod.getUUID());
        return true;
    }
}

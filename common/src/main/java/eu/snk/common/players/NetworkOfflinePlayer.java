/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players;

import eu.snk.common.database.model.PlayerTemplate;
import eu.snk.common.database.Database;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.squad.SquadRequest;
import eu.snk.common.utils.Ranks;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//TODO : Rework offline player
/**
 * Player who is not connected. His data is read and written directly in the database.
 *
 * <p>{@link #isExists()} must be checked before reading the data.
 */
public class NetworkOfflinePlayer extends SnkOfflinePlayer {
    private PlayerTemplate model;

    private UUID uuid;

    private List<Sanction.SanctionModel> sanctionList = new ArrayList<>();

    /**
     * Read a player.
     *
     * @param name name of the player
     * @param loadSanction if the sanctions are needed
     */
    public NetworkOfflinePlayer(String name, boolean loadSanction) {
        this(Database.players().findByName(name).orElse(null), loadSanction);
    }

    /**
     * Read a player.
     *
     * @param uuid unique id of the player
     * @param loadSanction if the sanctions are needed
     */
    public NetworkOfflinePlayer(UUID uuid, boolean loadSanction) {
        this(Database.players().findByUuid(uuid).orElse(null), loadSanction);

        this.uuid = uuid;
    }

    /**
     * Use a row already read from the database.
     *
     * @param model row of the player, or null if he has never joined the network
     * @param loadSanction if the sanctions are needed
     */
    public NetworkOfflinePlayer(PlayerTemplate model, boolean loadSanction) {
        this.model = model;

        if (isExists()) {
            this.uuid = UUID.fromString(model.getUuid().getValue());

            if (loadSanction) loadSanction();
        }
    }

    @Override
    public void initPlayer(String s) {
        this.model = Database.players().findByName(s).orElseThrow(() -> new IllegalArgumentException("Unknown player " + s));
        this.initPlayer(UUID.fromString(model.getUuid().getValue()));
    }

    @Override
    public void initPlayer(UUID uuid) {
        this.uuid = uuid;

        if (this.model == null) this.model = Database.players().findByUuid(uuid).orElse(null);

        loadSanction();
    }

    @Override
    public String getName() {
        return model.getName().getValue();
    }

    @Override
    public boolean isConnected() {
        return false;
    }

    @Override
    public void loadSanction() {
        this.sanctionList = Database.sanctions().findByTarget(getUUID());
    }

    @Override
    public long getSolde() {
        return Database.players().findWallet(uuid).getSolde();
    }

    @Override
    public long getCoins() {
        return 0;
    }

    @Override
    public String getScad() {
        return model.getScad();
    }

    @Override
    public void setSolde(long l) {
        Database.players().findWallet(uuid).set("member_solde", l);
    }

    @Override
    public void setCoins(long l) {}

    @Override
    public void setScad(String s) {
        model.set("member_scad", s);
    }

    @Override
    public long getPower() {
        return model.getPower();
    }

    @Override
    public void setPower(long l) {
        model.set("member_power", l);
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    @Override
    public RankList getRank() {
        RankList rank = Ranks.fromPower(getPower());

        return rank != null ? rank : RankList.PLAYER;
    }

    @Override
    public long getRankExpiration() {
        return model.getPowerReset();
    }

    @Override
    public void setRankExpiration(long l) {
        model.set("member_power_reset", l);
    }

    @Override
    public List<SquadRequest> getClosedSquadRequest() {
        return null;
    }

    @Override
    public SquadRequest getCurrentSquadRequest() {
        return null;
    }

    @Override
    public void setSquadRequest(SquadRequest squadRequest) {}

    @Override
    public void changeSquadRequestState(UUID uuid, SquadRequest.RequestState requestState) {}

    @Override
    public boolean isExists() {
        return model != null;
    }

    @Override
    public List<Sanction.SanctionModel> getSanction() {
        return sanctionList;
    }

    @Override
    public Sanction.SanctionModel getLastSanction(SanctionType sanctionType) {
        List<Sanction.SanctionModel> sanctionList = getSanction(sanctionType);
        if (sanctionList.isEmpty()) return null;

        return sanctionList.get(0);
    }
}

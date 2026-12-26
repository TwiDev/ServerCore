/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.rank;

import eu.snk.api.lang.Lang;

/**
 * Ranks of the players.
 *
 * <p>Each rank has a power: a player can do everything that the lower ranks can do. The symbols of the prefixes are drawn by the
 * resource pack.
 */
public enum RankList {
    /** Administrator. */
    ADMINISTRATOR(777, "001-ADMIN", Lang.get("ranks.administrator.prefix"), "", Lang.get("ranks.administrator.chat-color"),
            Lang.get("ranks.administrator.symbol")),
    /** Manager of a team. */
    RESPONSABLE(700, "020-RESP", Lang.get("ranks.responsable.prefix"), "", Lang.get("ranks.responsable.chat-color"),
            Lang.get("ranks.responsable.symbol")),
    /** Experienced moderator. */
    MODERATORPLUS(550, "040-MODOPLUS", Lang.get("ranks.moderatorplus.prefix"), "", Lang.get("ranks.moderatorplus.chat-color"),
            Lang.get("ranks.moderatorplus.symbol")),
    /** Moderator. */
    MODERATOR(500, "050-MODO", Lang.get("ranks.moderator.prefix"), "", Lang.get("ranks.moderator.chat-color"),
            Lang.get("ranks.moderator.symbol")),
    /** Developer. */
    DEVELOPER(400, "055-DEV", Lang.get("ranks.developer.prefix"), "", Lang.get("ranks.developer.chat-color"),
            Lang.get("ranks.developer.symbol")),
    /** Builder of the maps. */
    BUILDER(200, "060-BUILD", Lang.get("ranks.builder.prefix"), "", Lang.get("ranks.builder.chat-color"), Lang.get("ranks.builder.symbol")),
    /** Content creator of the team. */
    CONTENT(150, "065-CONTENT", Lang.get("ranks.content.prefix"), "", Lang.get("ranks.content.chat-color"),
            Lang.get("ranks.content.symbol")),
    /** Guide of the new players. First rank of the staff. */
    GUIDE(100, "070-GUIDE", Lang.get("ranks.guide.prefix"), "", Lang.get("ranks.guide.chat-color"), Lang.get("ranks.guide.symbol")),
    /** Friend of the staff. */
    FRIEND(60, "078-FRIEND", Lang.get("ranks.friend.prefix"), "", Lang.get("ranks.friend.chat-color"), Lang.get("ranks.friend.symbol")),
    /** Video maker or streamer. */
    MEDIA(55, "079-YTB", Lang.get("ranks.media.prefix"), "", Lang.get("ranks.media.chat-color"), Lang.get("ranks.media.symbol")),
    /** Highest rank of the store. */
    SUBSCRIBER(50, "080-SUB", Lang.get("ranks.subscriber.prefix"), "", Lang.get("ranks.subscriber.chat-color"),
            Lang.get("ranks.subscriber.symbol"), 35, 12, false, false, 50),
    /** Second rank of the store. */
    PREMIUM(40, "081-PREMIUM", Lang.get("ranks.premium.prefix"), "", Lang.get("ranks.premium.chat-color"), Lang.get("ranks.premium.symbol"),
            25, 8, false, false, 30),
    /** First rank of the store. */
    SUPPORT(30, "082-SUPPORT", Lang.get("ranks.support.prefix"), "", Lang.get("ranks.support.chat-color"), Lang.get("ranks.support.symbol"),
            15, 5, false, true, 15),
    /** Player who tested the server before its opening. */
    BETA(20, "090-BETA", Lang.get("ranks.beta.prefix"), "", Lang.get("ranks.beta.chat-color"), Lang.get("ranks.beta.symbol"), 5, 5, true,
            true, 0),
    /** Default rank. */
    PLAYER(0, "100-PLAYER", Lang.get("ranks.player.prefix"), "", Lang.get("ranks.player.chat-color"), Lang.get("ranks.player.symbol"), 5, 3,
            true, true, 0);

    final int power;
    final String prefix, suffix;
    final String chatSeparator;
    final String name;
    final String shortName;
    final int friendSlots;
    final int profileSlots;
    final boolean hasMainWaiting;
    final boolean hasWorldWaiting;
    final int cosmeticReduc;

    RankList(int power, String shortName, String prefix, String suffix, String chatSeparator, String name) {
        this(power, shortName, prefix, suffix, chatSeparator, name, 35, 12, false, false, 50);
    }

    RankList(int power, String shortName, String prefix, String suffix, String chatSeparator, String name, int friendSlots,
            int profileSlots, boolean hasMainWaiting, boolean hasWorldWaiting, int cosmeticReduc) {
        this.power = power;
        this.shortName = shortName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.chatSeparator = chatSeparator;
        this.name = name;
        this.friendSlots = friendSlots;
        this.profileSlots = profileSlots;
        this.hasMainWaiting = hasMainWaiting;
        this.hasWorldWaiting = hasWorldWaiting;
        this.cosmeticReduc = cosmeticReduc;
    }

    /** {@return the discount on the cosmetics, in percent} */
    public int getCosmeticReduc() {
        return cosmeticReduc;
    }

    /** {@return the maximum number of friends} */
    public int getFriendSlots() {
        return friendSlots;
    }

    /** {@return the maximum number of game profiles} */
    public int getProfileSlots() {
        return profileSlots;
    }

    /** {@return if the player waits in the main world. Not used by this project} */
    public boolean isHasMainWaiting() {
        return hasMainWaiting;
    }

    /** {@return if the player waits in the other worlds. Not used by this project} */
    public boolean isHasWorldWaiting() {
        return hasWorldWaiting;
    }

    /** {@return the name used to sort the ranks in the list of the players} */
    public String getShortName() {
        return shortName;
    }

    /** {@return the symbol of the rank} */
    public String getName() {
        return name;
    }

    /** {@return the power: the higher it is, the more the player can do} */
    public int getPower() {
        return power;
    }

    /** {@return the text displayed before the name} */
    public String getPrefix() {
        return prefix;
    }

    /** {@return the text displayed after the name} */
    public String getSuffix() {
        return suffix;
    }

    /** {@return the color of the messages in the chat} */
    public String getChatSeparator() {
        return chatSeparator;
    }
}

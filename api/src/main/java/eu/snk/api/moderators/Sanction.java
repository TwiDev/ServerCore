/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

import eu.snk.api.lang.Lang;
import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.utils.DateUtility;
import net.md_5.bungee.api.chat.ClickEvent;

import java.util.UUID;

/** Bans, mutes, warnings and kicks. */
public class Sanction {
    /** End timestamp of a sanction which never expires. */
    public static final long PERMANENT = -1L;

    /** End timestamp of a sanction without duration (kick, warning). */
    public static final long NO_DURATION = -2L;

    /** Sanction received by a player: row of the table {@code sanction}. */
    public static class SanctionModel extends SQLTemplate {
        /** Unique id of the player who receives the sanction. */
        @SQLColumn(columnName = "targetID") public SQLValue<String> targetID = new SQLValue<>(SanctionPlaceHolder.TARGET_ID);

        /** Unique id of the moderator. */
        @SQLColumn(columnName = "authorID") public SQLValue<String> authorID = new SQLValue<>(SanctionPlaceHolder.AUTHOR_ID);

        /** Type of sanction, see {@link SanctionType}. */
        @SQLColumn(columnName = "sanctionType") public SQLValue<String> sanctionType = new SQLValue<>(SanctionPlaceHolder.SANCTION_TYPE);

        /** Reason shown to the player. */
        @SQLColumn(columnName = "reason") public SQLValue<String> reason = new SQLValue<>(SanctionPlaceHolder.REASON);

        /** End timestamp in milliseconds, {@link #PERMANENT} or {@link #NO_DURATION}. */
        @SQLColumn(columnName = "endTS") public SQLValue<String> endTS = new SQLValue<>(SanctionPlaceHolder.END_TS);

        /** Unique id of the moderator who cancelled the sanction, or {@code none}. */
        @SQLColumn(columnName = "canceller") public String canceller = "none";

        /** Date of the sanction, filled by the database. */
        @SQLColumn(columnName = "sanctionTS", generated = true) public Object creationTS;

        /** Create a row with the default values. */
        public SanctionModel() {
            super("sanctionID", "sanction");
        }

        /** {@return the identifier of the sanction} */
        public Integer getSanctionID() {
            return Integer.parseInt(this.getPrimaryValue().toString());
        }

        /** {@return the unique id of the player who receives the sanction} */
        public UUID getTargetID() {
            return UUID.fromString(targetID.getValue());
        }

        /** {@return the unique id of the moderator} */
        public UUID getAuthorID() {
            return UUID.fromString(authorID.getValue());
        }

        /** {@return the type of sanction} */
        public SanctionType getSanctionType() {
            return SanctionType.getSanctionType(sanctionType.getValue());
        }

        /** {@return the reason shown to the player} */
        public String getReason() {
            return reason.getValue();
        }

        /** {@return the end timestamp in milliseconds, {@link #PERMANENT} or {@link #NO_DURATION}} */
        public long getEndTS() {
            return Long.parseLong(String.valueOf(endTS));
        }

        /**
         * Date of the sanction, filled by the database.
         *
         * @return the timestamp, or -1 if it is not known
         */
        public long getCreationTS() {
            return DateUtility.toMillis(creationTS);
        }

        /**
         * Cancel the sanction. Nothing happens if it is already cancelled.
         *
         * @param uuid unique id of the moderator who cancels it
         */
        public void setCanceller(UUID uuid) {
            if (!isCancelled()) this.set("canceller", uuid.toString());
        }

        /** {@return the unique id of the moderator who cancelled the sanction, or null} */
        public UUID getCanceller() {
            return canceller.equals("none") ? null : UUID.fromString(canceller);
        }

        /** {@return if a moderator has cancelled the sanction} */
        public boolean isCancelled() {
            return getCanceller() != null;
        }

        /** {@return if the sanction is not permanent} */
        public boolean hasSanctionEnd() {
            return this.getEndTS() != PERMANENT;
        }

        /** {@return if the sanction applies now: neither cancelled nor finished} */
        public boolean isEffective() {
            if (isCancelled()) return false;

            if (!hasSanctionEnd()) return true;
            return getEndTS() > DateUtility.getCurrentTimeStamp();
        }

        /** {@return the message displayed when the player is disconnected} */
        public TextComponentBuilder getSancMessage() {
            if (getSanctionID() == null) return null;

            TextComponentBuilder tcb = TextComponentBuilder.createTextComponent(Lang.get("sanction-screen.title"));
            tcb.appendText(Lang.get("sanction-screen.type", "type", getSanctionType().getName().toLowerCase()));
            tcb.appendText(Lang.get("sanction-screen.reason", "reason", getReason()));
            long sanctionEnd = getEndTS();

            if (sanctionEnd == PERMANENT) {
                tcb.appendText(Lang.get("sanction-screen.permanent"));
            } else if (sanctionEnd != NO_DURATION) { // Kicks and warnings do not expire
                tcb.appendText(Lang.get("sanction-screen.expiration", "date", DateUtility.getMessage(sanctionEnd)));
            }

            tcb.appendText(Lang.get("sanction-screen.appeal"));
            tcb.appendNewComponentBuilder(Lang.get("sanction-screen.appeal-link"))
                    .setOnClick(ClickEvent.Action.OPEN_URL, Lang.get("links.discord-invite"))
                    .appendNewComponentBuilder(Lang.get("sanction-screen.id", "id", getSanctionID()));

            return tcb;
        }
    }

    /** Values given when a sanction is created. */
    public enum SanctionPlaceHolder implements SQLPlaceHolders {

        /** Unique id of the player. */
        TARGET_ID,
        /** Unique id of the moderator. */
        AUTHOR_ID,
        /** Type of sanction. */
        SANCTION_TYPE,
        /** Reason shown to the player. */
        REASON,
        /** End timestamp. */
        END_TS

    }
}

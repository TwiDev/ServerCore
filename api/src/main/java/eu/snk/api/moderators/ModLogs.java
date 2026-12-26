/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

import eu.snk.api.SnkAPI;
import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.utils.DateUtility;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Trace of an action of a moderator, saved in {@code moderators_logs}. */
public class ModLogs {
    /** Row of the database. */
    protected final ModLogsTemplate modLogsModels;

    /**
     * Save an action.
     *
     * @param author unique id of the moderator
     * @param data details of the action
     * @param reason reason given by the moderator
     * @param action type of action
     */
    public ModLogs(UUID author, String data, String reason, Actions action) {
        Map<SQLPlaceHolders, Object> values = new HashMap<>();
        values.put(ModLogsPlaceHolder.AUTHOR, author.toString());
        values.put(ModLogsPlaceHolder.DATA, data);
        values.put(ModLogsPlaceHolder.REASON, reason);
        values.put(ModLogsPlaceHolder.ACTION, action.getName());

        this.modLogsModels = new SQLManager<>(SnkAPI.get().getSQLDriver(), ModLogsTemplate.class, new SQLPlaceHolder(values)).insert();
    }

    /** {@return the date of the action, in milliseconds} */
    public Long getTime() {
        return modLogsModels.getTime();
    }

    /** {@return the details of the action} */
    public String getData() {
        return modLogsModels.getData();
    }

    /** {@return the unique id of the moderator, as text} */
    public String getAuthor() {
        return modLogsModels.getAuthor();
    }

    /** {@return the reason given by the moderator} */
    public String getReason() {
        return modLogsModels.getReason();
    }

    /** {@return the type of action} */
    public Actions getAction() {
        return Actions.getAction(modLogsModels.getAction());
    }

    /** Table {@code moderators_logs}. */
    public static class ModLogsTemplate extends SQLTemplate {
        /** Unique id of the moderator. */
        @SQLColumn(columnName = "author") public SQLValue<String> author = new SQLValue<>(ModLogsPlaceHolder.AUTHOR);

        /** Details of the action. */
        @SQLColumn(columnName = "data") public SQLValue<String> data = new SQLValue<>(ModLogsPlaceHolder.DATA);

        /** Reason given by the moderator. */
        @SQLColumn(columnName = "reason") public SQLValue<String> reason = new SQLValue<>(ModLogsPlaceHolder.REASON);

        /** Type of action. */
        @SQLColumn(columnName = "action") public SQLValue<String> action = new SQLValue<>(ModLogsPlaceHolder.ACTION);

        /** Date of the action, filled by the database. */
        @SQLColumn(columnName = "time", generated = true) public Object time;

        /** Create a row with the default values. */
        public ModLogsTemplate() {
            super("id", "moderators_logs");
        }

        /** {@return the date of the action, in milliseconds} */
        public long getTime() {
            return DateUtility.toMillis(time);
        }

        /** {@return the unique id of the moderator, as text} */
        public String getAuthor() {
            return author.getValue();
        }

        /** {@return the details of the action} */
        public String getData() {
            return data.getValue();
        }

        /** {@return the reason given by the moderator} */
        public String getReason() {
            return reason.getValue();
        }

        /** {@return the name of the type of action} */
        public String getAction() {
            return action.getValue();
        }

        /** {@return the type of action} */
        public Actions getActions() {
            return Actions.getAction(getAction());
        }
    }

    /** Values given when an action is saved. */
    public enum ModLogsPlaceHolder implements SQLPlaceHolders {

        /** Unique id of the moderator. */
        AUTHOR,
        /** Details of the action. */
        DATA,
        /** Reason given by the moderator. */
        REASON,
        /** Type of action. */
        ACTION

    }
}

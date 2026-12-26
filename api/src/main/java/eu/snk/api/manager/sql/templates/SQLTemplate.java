/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql.templates;

import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.manager.sql.SQLStatements;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Description of a table, and one of its rows.
 *
 * <p>Each field annotated with {@link SQLColumn} is a column. Its initial value is the value given to the new rows. When it depends on
 * the context, such as the name of the player, the field is a {@link SQLValue} which refers to a placeholder.
 *
 * <pre>{@code
 * @Getter
 * public class PlayerTemplate extends SQLTemplate {
 *     @SQLColumn(columnName = "member_name")
 *     private SQLValue<String> name = new SQLValue<>(DefaultsHolders.PLAYER_NAME);
 *
 *     @SQLColumn(columnName = "member_power")
 *     private long power = 0;
 *
 *     public PlayerTemplate() {
 *         super("member_uuid", "members");
 *     }
 * }
 * }</pre>
 *
 * <p>The rows are read and created by {@link eu.snk.api.manager.sql.SQLManager}.
 */
public abstract class SQLTemplate {
    /** Value of each column, by column name. */
    @Getter private final Map<String, SQLField> fields = new LinkedHashMap<>();

    /** Name of the column which identifies a row. */
    @Getter private final String primaryKey;

    /** Name of the table. */
    @Getter private final String table;

    /** If this object was read from the database. */
    @Getter private boolean exists = false;

    /** Primary key of the row, or null if it was not read from the database. */
    @Getter private Object primaryValue = null;

    /** Values of the placeholders, or null. */
    @Getter @Setter private SQLPlaceHolder placeHolder = null;

    /** Connection used to save the changes. */
    @Getter(AccessLevel.PROTECTED) @Setter private SQLConnection connection = null;

    /**
     * Describe a table.
     *
     * @param primaryKey name of the column which identifies a row
     * @param table name of the table
     */
    protected SQLTemplate(String primaryKey, String table) {
        this.primaryKey = primaryKey;
        this.table = table;
    }

    /**
     * Read the default value of each column, and replace the placeholders by their value.
     */
    public void load() {
        SQLTemplateMapping<? extends SQLTemplate> mapping = SQLTemplateMapping.of(getClass());
        // The fields of this object may already contain the values of a row
        SQLTemplate defaults = mapping.newInstance();

        mapping.getFields().forEach((columnName, javaField) -> {
            Object defaultValue = read(javaField, defaults);

            if (defaultValue instanceof SQLValue<?> && placeHolder != null) {
                SQLValue<?> sqlValue = (SQLValue<?>) defaultValue;

                if (placeHolder.getVars().containsKey(sqlValue.getPlaceHolders())) {
                    sqlValue.setValue(placeHolder.getVars().get(sqlValue.getPlaceHolders()));
                }
            }

            fields.put(columnName, new SQLField(javaField.getAnnotation(SQLColumn.class), defaultValue));
        });
    }

    /**
     * Copy a row into this object. The columns which are not declared in the template are ignored.
     *
     * @param row result placed on the row to read
     * @throws SQLException if a column cannot be read
     */
    public void populate(ResultSet row) throws SQLException {
        if (fields.isEmpty()) this.load();

        ResultSetMetaData metaData = row.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String columnName = metaData.getColumnName(i);
            Object value = row.getObject(i);

            if (columnName.equalsIgnoreCase(primaryKey)) {
                this.primaryValue = value;
            }
            String declaredColumn = SQLTemplateMapping.of(getClass()).findColumn(columnName);
            if (declaredColumn != null) {
                this.write(declaredColumn, value);
            }
        }

        this.exists = true;
    }

    /** {@return the column used to find a row when its primary key is not known, or null} */
    public SQLField getPrimaryColumn() {
        return fields.values().stream().filter(field -> field.getColumn().primaryColumn()).findFirst().orElse(null);
    }

    /**
     * Change a column in this object and in the database. The request is sent on another thread.
     *
     * @param columnName name of the column. The unknown columns and the primary key are ignored
     * @param value new value
     * @return the future number of modified rows
     */
    public CompletableFuture<Integer> set(String columnName, Object value) {
        return this.setAll(Collections.singletonMap(columnName, value));
    }

    /**
     * Change several columns with a single request. The request is sent on another thread.
     *
     * @param values new value of each column. The unknown columns and the primary key are ignored
     * @return the future number of modified rows
     * @throws IllegalStateException if this object was not read from the database
     */
    public CompletableFuture<Integer> setAll(Map<String, ?> values) {
        List<String> columns = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();

        values.forEach((columnName, value) -> {
            if (columnName.equals(primaryKey) || !fields.containsKey(columnName)) return;

            this.write(columnName, value);
            columns.add(columnName);
            parameters.add(SQLValue.unwrap(fields.get(columnName).getValue()));
        });
        if (columns.isEmpty()) return CompletableFuture.completedFuture(0);

        if (connection == null || primaryValue == null) {
            throw new IllegalStateException("This row of " + table + " was not read from the database");
        }

        parameters.add(primaryValue);
        return connection.updateAsync(SQLStatements.update(table, columns, primaryKey), parameters.toArray());
    }

    /**
     * Change the Java field of a column, converting the value to its type.
     */
    private void write(String columnName, Object value) {
        Field javaField = SQLTemplateMapping.of(getClass()).getFields().get(columnName);

        try {
            Object newValue;
            if (javaField.getType() == SQLValue.class) {
                SQLValue<?> sqlValue = (SQLValue<?>) javaField.get(this);
                sqlValue.setValue(SQLValue.unwrap(value));
                newValue = sqlValue;
            } else {
                newValue = SQLConverter.convert(SQLValue.unwrap(value), javaField.getType());
                // An empty column keeps the default value of the numbers and booleans
                if (newValue == null && javaField.getType().isPrimitive()) newValue = javaField.get(this);
                javaField.set(this, newValue);
            }

            fields.get(columnName).setValue(newValue);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to change the column " + columnName + " of " + table, e);
        }
    }

    private static Object read(Field field, Object target) {
        try {
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read " + field, e);
        }
    }

    /**
     * Declares that a field is a column of the table.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface SQLColumn {
        /** {@return the name of the column} */
        String columnName();

        /** {@return if the column can be used to find a row, when the primary key is generated by the database} */
        boolean primaryColumn() default false;

        /** {@return if the column contains a JSON map. It is stored as a map in Redis, so its keys can be changed one by one} */
        boolean isMap() default false;

        /** {@return if the column is filled by the database, such as a creation date. It is read but never written} */
        boolean generated() default false;
    }

    /**
     * Value of a column in a row.
     */
    @Getter
    public static class SQLField {
        /** Description of the column. */
        private final SQLColumn column;

        /** Value given to the new rows. */
        private final Object defaultValue;

        /** Value read from the database, or null. */
        @Setter(AccessLevel.PACKAGE) private Object value = null;

        /**
         * Create an empty column.
         *
         * @param column description of the column
         * @param defaultValue value given to the new rows
         */
        SQLField(SQLColumn column, Object defaultValue) {
            this.column = column;
            this.defaultValue = defaultValue;
        }
    }
}

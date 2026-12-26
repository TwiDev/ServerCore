/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql.templates;

import eu.snk.api.manager.sql.templates.SQLTemplate.SQLColumn;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Link between the fields of a template class and the columns of its table.
 *
 * <p>The class is read by reflection only once, then the mapping is kept in memory.
 *
 * @param <E> template class
 */
public final class SQLTemplateMapping<E extends SQLTemplate> {
    private static final Map<Class<?>, SQLTemplateMapping<?>> CACHE = new ConcurrentHashMap<>();

    private final Constructor<E> constructor;

    /** Java field of each column, in the order of the class. */
    private final Map<String, Field> fields;

    private SQLTemplateMapping(Class<E> templateClass) {
        try {
            this.constructor = templateClass.getDeclaredConstructor();
            this.constructor.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(templateClass.getName() + " needs a constructor without parameter", e);
        }

        Map<String, Field> columns = new LinkedHashMap<>();
        for (Field field : templateClass.getDeclaredFields()) {
            SQLColumn column = field.getAnnotation(SQLColumn.class);
            if (column == null) continue;

            field.setAccessible(true);
            columns.put(column.columnName(), field);
        }
        this.fields = Collections.unmodifiableMap(columns);
    }

    /**
     * Get the mapping of a template class.
     *
     * @param templateClass template class
     * @param <E> template class
     * @return the mapping, created on the first call
     * @throws IllegalArgumentException if the class has no constructor without parameter
     */
    @SuppressWarnings("unchecked")
    public static <E extends SQLTemplate> SQLTemplateMapping<E> of(Class<E> templateClass) {
        return (SQLTemplateMapping<E>) CACHE.computeIfAbsent(templateClass, key -> new SQLTemplateMapping<>(templateClass));
    }

    /** {@return a new template, with the initial value of its fields} */
    public E newInstance() {
        try {
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to create a " + constructor.getName(), e);
        }
    }

    /**
     * Find the column of the template which matches a column of a result. SQL does not distinguish upper and lower case.
     *
     * @param name name of the column in the result
     * @return the name declared in the template, or null if the column is not declared
     */
    String findColumn(String name) {
        if (fields.containsKey(name)) return name;

        return fields.keySet().stream().filter(name::equalsIgnoreCase).findFirst().orElse(null);
    }

    /** {@return the Java field of each column} */
    Map<String, Field> getFields() {
        return fields;
    }
}

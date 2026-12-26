/*
 * Based on AdvancementAPI (io.chazza.advancementapi) by charliej, edited by GiansCode.
 * Modified for SNK France.
 *
 * TODO: check the license of the original project before publishing this file, see THIRD_PARTY_NOTICES.md.
 */

package eu.snk.tools.advancements;

import com.google.gson.JsonObject;
import org.bukkit.inventory.ItemStack;

/** Condition needed to complete a {@link Trigger}. */
public class Condition {
    /** Name of the condition. */
    protected String name;
    /** Expected value. */
    protected JsonObject set;

    private Condition(String name, JsonObject set) {
        this.name = name;
        this.set = set;
    }

    /**
     * Describe a condition.
     *
     * @param name name of the condition
     * @param itemStack expected value
     * @return the builder
     */
    public static ConditionBuilder builder(String name, JsonObject itemStack) {
        return new Condition.ConditionBuilder().name(name).set(itemStack);
    }

    /**
     * Describe a condition about an item.
     *
     * @param name name of the condition
     * @param itemStack expected item
     * @return the builder
     */
    public static ConditionBuilder builder(String name, ItemStack itemStack) {
        return Condition.builder(name, convertItemToJSON(itemStack));
    }

    //BEGIN UTIL
    private static JsonObject convertItemToJSON(ItemStack item) {
        JsonObject itemJSON = new JsonObject();
        itemJSON.addProperty("item", "minecraft:" + item.getType().name().toLowerCase());
        itemJSON.addProperty("amount", item.getAmount());
        itemJSON.addProperty("data", item.getData().getData());
        return itemJSON;
    }

    /** Describes a condition step by step. */
    public static class ConditionBuilder {
        private String name;
        private JsonObject set;

        ConditionBuilder() {}

        /**
         * Change the name.
         *
         * @param name new name
         * @return this object
         */
        public Condition.ConditionBuilder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Change the expected value.
         *
         * @param set new value
         * @return this object
         */
        public Condition.ConditionBuilder set(JsonObject set) {
            this.set = set;
            return this;
        }

        /**
         * Create the condition.
         *
         * @return the condition
         */
        public Condition build() {
            return new Condition(name, set);
        }

        /** {@return the values of the builder} */
        public String toString() {
            return "io.chazza.advancementapi.Condition.ConditionBuilder(name=" + this.name + ", set=" + this.set + ")";
        }
    }
}

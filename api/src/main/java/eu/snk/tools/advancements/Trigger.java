/*
 * Based on AdvancementAPI (io.chazza.advancementapi) by charliej, edited by GiansCode.
 * Modified for SNK France.
 *
 * TODO: check the license of the original project before publishing this file, see THIRD_PARTY_NOTICES.md.
 */

package eu.snk.tools.advancements;

import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

/** Action of the player which completes an advancement. */
public class Trigger {
    /** Kind of action. */
    protected TriggerType type;
    /** Unique name of the action in the advancement. */
    protected String name;
    /** Conditions of the action. */
    protected Set<Condition.ConditionBuilder> conditions;

    private Trigger(TriggerType type, String name, Set<Condition.ConditionBuilder> conditions) {
        this.type = type;
        this.name = name;
        this.conditions = conditions;
    }

    /**
     * Describe an action.
     *
     * @param type kind of action
     * @param name unique name of the action in the advancement
     * @return the builder
     */
    public static TriggerBuilder builder(TriggerType type, String name) {
        return new TriggerBuilder().type(type).name(name);
    }

    /** {@return the action in the format of Minecraft} */
    public JsonObject toJsonObject() {
        JsonObject triggerObj = new JsonObject();

        final JsonObject advConditions = new JsonObject();
        triggerObj.addProperty("trigger", "minecraft:" + this.type.toString().toLowerCase());
        this.conditions.forEach(conditionBuilder -> {
            Condition condition = conditionBuilder.build();
            advConditions.add(condition.name, condition.set);
        });
        if (!this.conditions.isEmpty()) triggerObj.add("conditions", advConditions);

        return triggerObj;
    }

    /** Kinds of actions known by Minecraft. See the page "Advancement definition" of the Minecraft Wiki. */
    public enum TriggerType {
        /** Checked at each tick. */
        ARBITRARY_PLAYER_TICK,
        /** Breed animals. */
        BRED_ANIMALS,
        /** Brew a potion. */
        BREWED_POTION,
        /** Go to another dimension. */
        CHANGED_DIMENSION,
        /** Build a beacon. */
        CONSTRUCT_BEACON,
        /** Eat or drink an item. */
        CONSUME_ITEM,
        /** Cure a zombie villager. */
        CURED_ZOMBIE_VILLAGER,
        /** Enchant an item. */
        ENCHANTED_ITEM,
        /** Go into a block. */
        ENTER_BLOCK,
        /** Be hurt by an entity. */
        ENTITY_HURT_PLAYER,
        /** Be killed by an entity. */
        ENTITY_KILLED_PLAYER,
        /** Never completed by Minecraft: only the code can complete it. */
        IMPOSSIBLE,
        /** Change the content of the inventory. */
        INVENTORY_CHANGED,
        /** Damage an item. */
        ITEM_DURABILITY_CHANGED,
        /** Levitate. */
        LEVITATION,
        /** Be at a given place. */
        LOCATION,
        /** Place a block. */
        PLACED_BLOCK,
        /** Hurt an entity. */
        PLAYER_HURT_ENTITY,
        /** Kill an entity. */
        PLAYER_KILLED_ENTITY,
        /** Unlock a recipe. */
        RECIPE_UNLOCKED,
        /** Sleep in a bed. */
        SLEPT_IN_BED,
        /** Summon an entity. */
        SUMMONED_ENTITY,
        /** Tame an animal. */
        TAME_ANIMAL,
        /** Always completed. */
        TICK,
        /** Use an eye of ender. */
        USED_ENDER_EYE,
        /** Trade with a villager. */
        VILLAGER_TRADE
    }

    /** Describes an action step by step. */
    public static class TriggerBuilder {
        private TriggerType type;
        private String name;
        private ArrayList<Condition.ConditionBuilder> conditions;

        TriggerBuilder() {}

        /**
         * Change the kind of action.
         *
         * @param type new kind
         * @return this object
         */
        public Trigger.TriggerBuilder type(TriggerType type) {
            this.type = type;
            return this;
        }

        /**
         * Change the name.
         *
         * @param name new name
         * @return this object
         */
        public Trigger.TriggerBuilder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Add a condition.
         *
         * @param condition condition to add
         * @return this object
         */
        public Trigger.TriggerBuilder condition(Condition.ConditionBuilder condition) {
            if (this.conditions == null) this.conditions = new ArrayList<Condition.ConditionBuilder>();
            this.conditions.add(condition);
            return this;
        }

        /**
         * Add several conditions.
         *
         * @param conditions conditions to add
         * @return this object
         */
        public Trigger.TriggerBuilder conditions(Collection<? extends Condition.ConditionBuilder> conditions) {
            if (this.conditions == null) this.conditions = new ArrayList<Condition.ConditionBuilder>();
            this.conditions.addAll(conditions);
            return this;
        }

        /**
         * Remove every condition.
         *
         * @return this object
         */
        public Trigger.TriggerBuilder clearConditions() {
            if (this.conditions != null) this.conditions.clear();

            return this;
        }

        /**
         * Create the action.
         *
         * @return the action
         */
        public Trigger build() {
            Set<Condition.ConditionBuilder> conditions;
            switch (this.conditions == null ? 0 : this.conditions.size()) {
                case 0:
                    conditions = java.util.Collections.emptySet();
                    break;
                case 1:
                    conditions = java.util.Collections.singleton(this.conditions.get(0));
                    break;
                default:
                    conditions = new java.util.LinkedHashSet<Condition.ConditionBuilder>(this.conditions.size() < 1073741824
                                    ? 1 + this.conditions.size() + (this.conditions.size() - 3) / 3
                                    : Integer.MAX_VALUE);
                    conditions.addAll(this.conditions);
                    conditions = java.util.Collections.unmodifiableSet(conditions);
            }

            return new Trigger(type, name, conditions);
        }

        /** {@return the values of the builder} */
        public String toString() {
            return "io.chazza.advancementapi.Trigger.TriggerBuilder(type=" + this.type + ", name=" + this.name
                    + ", conditions=" + this.conditions + ")";
        }
    }
}

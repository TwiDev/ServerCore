/*
 * Based on AdvancementAPI (io.chazza.advancementapi) by charliej, edited by GiansCode.
 * Modified for SNK France.
 *
 * TODO: check the license of the original project before publishing this file, see THIRD_PARTY_NOTICES.md.
 */

package eu.snk.tools.advancements;

import java.util.logging.Level;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

/**
 * Created by charliej on 14/05/2017.
 * Edited by GiansCode.
 */
public class AdvancementAPI {
    private static final Gson gson = new Gson();

    private NamespacedKey id;
    private String parent, icon, background;
    private TextComponent title, description;
    private FrameType frame;
    private boolean announce = true, toast = true, hidden = true;
    private int counter = 1;

    private Set<Trigger.TriggerBuilder> triggers;

    private AdvancementAPI(NamespacedKey id, String parent, String icon, String background, TextComponent title, TextComponent description,
            FrameType frame, boolean announce, boolean toast, boolean hidden, int counter, Set<Trigger.TriggerBuilder> triggers) {
        this.id = id;
        this.parent = parent;
        this.icon = icon;
        this.background = background;
        this.title = title;
        this.description = description;
        this.frame = frame;
        this.announce = announce;
        this.toast = toast;
        this.hidden = hidden;
        this.counter = counter;
        this.triggers = triggers;
    }

    /**
     * Describe a new advancement.
     *
     * @param id unique key of the advancement
     * @return the builder
     */
    public static AdvancementAPIBuilder builder(NamespacedKey id) {
        return new AdvancementAPIBuilder().id(id);
    }

    /**
     * Write the advancement in the files of a world.
     *
     * @param world name of the world
     */
    @Deprecated
    public void save(String world) {
        this.save(Bukkit.getWorld(world));
    }

    /**
     * Write the advancement in the files of a world.
     *
     * @param world world which receives the file
     */
    @Deprecated
    public void save(World world) {
        File file = new File(world.getWorldFolder(),
                "data" + File.separator + "advancements" + File.separator + id.getNamespace() + File.separator + id.getKey() + ".json");

        File dir = file.getParentFile();

        if (dir.mkdirs() || dir.exists()) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(getJSON());
                Bukkit.getLogger().info("[AdvancementAPI] Created " + id.toString());
            } catch (IOException e) {
                Bukkit.getLogger().log(Level.WARNING, "[AdvancementAPI] Unable to create " + id, e);
            }
        }
    }

    /** {@return the advancement in the format of Minecraft} */
    public String getJSON() {
        JsonObject json = new JsonObject();

        JsonObject icon = new JsonObject();
        icon.addProperty("item", getIcon());

        JsonObject display = new JsonObject();
        display.add("icon", icon);
        display.add("title", getJsonFromComponent(getTitle()));
        display.add("description", getJsonFromComponent(getDescription()));
        display.addProperty("background", getBackground());
        display.addProperty("frame", getFrame().toString());
        display.addProperty("announce_to_chat", announce);
        display.addProperty("show_toast", toast);
        display.addProperty("hidden", hidden);

        json.addProperty("parent", getParent());

        JsonObject criteria = new JsonObject();

        //Changed to normal comment as JavaDocs are not displayed here @PROgrm_JARvis
        /*
		 * Define each criteria, for each criteria in list,
		 * add items, trigger and conditions
		 */

        for (Trigger.TriggerBuilder triggerBuilder : getTriggers()) {
            Trigger trigger = triggerBuilder.build();
            criteria.add(trigger.name, trigger.toJsonObject());
        }

        json.add("criteria", criteria);
        json.add("display", display);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        return gson.toJson(json);
    }

    /** {@return the material of the icon} */
    public String getIcon() {
        return this.icon;
    }

    /**
     * Convert a text to JSON.
     *
     * @param textComponent text to convert
     * @return the JSON
     */
    public static JsonElement getJsonFromComponent(TextComponent textComponent) {
        return gson.fromJson(ComponentSerializer.toString(textComponent), JsonElement.class);
    }

    /** {@return the title} */
    public TextComponent getTitle() {
        return this.title;
    }

    /** {@return the description} */
    public TextComponent getDescription() {
        return this.description;
    }

    /** {@return the texture behind the advancements} */
    public String getBackground() {
        return this.background;
    }

    /** {@return the shape of the icon} */
    public FrameType getFrame() {
        return this.frame;
    }

    /** {@return the key of the previous advancement, or null} */
    public String getParent() {
        return this.parent;
    }

    /** {@return the actions which give the advancement} */
    public Set<Trigger.TriggerBuilder> getTriggers() {
        return this.triggers;
    }

    /**
     * Show the advancement to players as a notification, then remove it.
     *
     * @param plugin plugin which schedules the removal
     * @param players players who see it
     * @return this object
     */
    public AdvancementAPI show(JavaPlugin plugin, Player... players) {
        add();
        grant(players);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            revoke(players);
            remove();
        }, 20L);
        return this;
    }

    /**
     * Register the advancement on the server.
     *
     * @return this object
     */
    @SuppressWarnings("deprecation")
    public AdvancementAPI add() {
        try {
            Bukkit.getUnsafe().loadAdvancement(id, getJSON());
            Bukkit.getLogger().info("Successfully registered advancement.");
        } catch (IllegalArgumentException e) {
            Bukkit.getLogger().info("Error registering advancement. It seems to already exist!");
        }
        return this;
    }

    /**
     * Give the advancement.
     *
     * @param players players who receive it
     * @return this object
     */
    public AdvancementAPI grant(Player... players) {
        Advancement advancement = getAdvancement();
        for (Player player : players) {
            if (!player.getAdvancementProgress(advancement).isDone()) {
                Collection<String> remainingCriteria = player.getAdvancementProgress(advancement).getRemainingCriteria();
                Bukkit.getLogger().info(remainingCriteria.toString());
                for (String remainingCriterion : remainingCriteria)
                    player.getAdvancementProgress(getAdvancement()).awardCriteria(remainingCriterion);
            }
        }
        return this;
    }

    /**
     * Take the advancement back.
     *
     * @param players players who lose it
     * @return this object
     */
    public AdvancementAPI revoke(Player... players) {
        Advancement advancement = getAdvancement();
        for (Player player : players) {
            if (player.getAdvancementProgress(advancement).isDone()) {
                Collection<String> awardedCriteria = player.getAdvancementProgress(advancement).getAwardedCriteria();
                Bukkit.getLogger().info(awardedCriteria.toString());
                for (String awardedCriterion : awardedCriteria)
                    player.getAdvancementProgress(getAdvancement()).revokeCriteria(awardedCriterion);
            }
        }
        return this;
    }

    /**
     * Remove the advancement from the server.
     *
     * @return this object
     */
    @SuppressWarnings("deprecation")
    public AdvancementAPI remove() {
        Bukkit.getUnsafe().removeAdvancement(id);
        return this;
    }

    /** {@return the Bukkit advancement, or null if it is not registered} */
    public Advancement getAdvancement() {
        return Bukkit.getAdvancement(id);
    }

    /**
     * Add one step to the progress of a player.
     *
     * @param player player to change
     * @return false if nothing changed
     */
    public boolean counterUp(Player player) {
        String criteriaString = null;
        for (String criteria : getAdvancement().getCriteria()) {
            if (player.getAdvancementProgress(getAdvancement()).getDateAwarded(criteria) != null) {
                criteriaString = criteria;
            } else {
                break;
            }
        }
        if (criteriaString == null) return false;
        player.getAdvancementProgress(getAdvancement()).awardCriteria(criteriaString);
        return true;
    }

    /**
     * Remove one step from the progress of a player.
     *
     * @param player player to change
     * @return false if nothing changed
     */
    public boolean counterDown(Player player) {
        String criteriaString = null;
        for (String criteria : getAdvancement().getCriteria()) {
            if (player.getAdvancementProgress(getAdvancement()).getDateAwarded(criteria) != null) {
                criteriaString = criteria;
            } else {
                break;
            }
        }
        if (criteriaString == null) return false;
        player.getAdvancementProgress(getAdvancement()).revokeCriteria(criteriaString);
        return true;
    }

    /**
     * Remove the progress of a player.
     *
     * @param player player to change
     */
    public void counterReset(Player player) {
        for (String criteria : getAdvancement().getCriteria()) {
            if (player.getAdvancementProgress(getAdvancement()).getDateAwarded(criteria) != null) {
                player.getAdvancementProgress(getAdvancement()).revokeCriteria(criteria);
            }
        }
    }

    /** {@return the unique key} */
    public NamespacedKey getId() {
        return this.id;
    }

    /** {@return if the advancement is announced in the chat} */
    public boolean isAnnounce() {
        return this.announce;
    }

    /** {@return if a notification is displayed} */
    public boolean isToast() {
        return this.toast;
    }

    /** {@return if the advancement is hidden until it is completed} */
    public boolean isHidden() {
        return this.hidden;
    }

    /** {@return the number of steps} */
    public int getCounter() {
        return this.counter;
    }

    /** Describes an advancement step by step. */
    public static class AdvancementAPIBuilder {
        private NamespacedKey id;
        private String parent;
        private String icon;
        private String background;
        private TextComponent title;
        private TextComponent description;
        private FrameType frame;
        private boolean announce;
        private boolean toast;
        private boolean hidden;
        private int counter;
        private ArrayList<Trigger.TriggerBuilder> triggers;

        AdvancementAPIBuilder() {}

        /**
         * Change the title.
         *
         * @param title new title
         * @return this object
         */
        public AdvancementAPIBuilder title(String title) {
            this.title = new TextComponent(title);

            return this;
        }

        /**
         * Change the title.
         *
         * @param title new title
         * @return this object
         */
        public AdvancementAPIBuilder title(TextComponent title) {
            this.title = title;

            return this;
        }

        /**
         * Change the description.
         *
         * @param description new description
         * @return this object
         */
        public AdvancementAPIBuilder description(String description) {
            this.description = new TextComponent(description);
            return this;
        }

        /**
         * Change the description.
         *
         * @param description new description
         * @return this object
         */
        public AdvancementAPIBuilder description(TextComponent description) {
            this.description = description;
            return this;
        }

        /**
         * Change the unique key.
         *
         * @param id new key
         * @return this object
         */
        public AdvancementAPIBuilder id(NamespacedKey id) {
            this.id = id;
            return this;
        }

        /**
         * Place the advancement after another one.
         *
         * @param parent key of the previous advancement
         * @return this object
         */
        public AdvancementAPIBuilder parent(String parent) {
            this.parent = parent;
            return this;
        }

        /**
         * Change the icon.
         *
         * @param icon material of the icon, for example {@code minecraft:paper}
         * @return this object
         */
        public AdvancementAPIBuilder icon(String icon) {
            this.icon = icon;
            return this;
        }

        /**
         * Change the texture behind the advancements.
         *
         * @param background path of the texture
         * @return this object
         */
        public AdvancementAPIBuilder background(String background) {
            this.background = background;
            return this;
        }

        /**
         * Change the shape of the icon.
         *
         * @param frame new shape
         * @return this object
         */
        public AdvancementAPIBuilder frame(FrameType frame) {
            this.frame = frame;
            return this;
        }

        /**
         * Choose if the advancement is announced in the chat.
         *
         * @param announce true to announce it
         * @return this object
         */
        public AdvancementAPIBuilder announce(boolean announce) {
            this.announce = announce;
            return this;
        }

        /**
         * Choose if a notification is displayed.
         *
         * @param toast true to display it
         * @return this object
         */
        public AdvancementAPIBuilder toast(boolean toast) {
            this.toast = toast;
            return this;
        }

        /**
         * Choose if the advancement is hidden until it is completed.
         *
         * @param hidden true to hide it
         * @return this object
         */
        public AdvancementAPIBuilder hidden(boolean hidden) {
            this.hidden = hidden;
            return this;
        }

        /**
         * Change the number of steps.
         *
         * @param counter new number
         * @return this object
         */
        public AdvancementAPIBuilder counter(int counter) {
            this.counter = counter;
            return this;
        }

        /**
         * Add an action which gives the advancement.
         *
         * @param trigger action to add
         * @return this object
         */
        public AdvancementAPIBuilder trigger(Trigger.TriggerBuilder trigger) {
            if (this.triggers == null) this.triggers = new ArrayList<Trigger.TriggerBuilder>();
            this.triggers.add(trigger);
            return this;
        }

        /**
         * Add several actions which give the advancement.
         *
         * @param triggers actions to add
         * @return this object
         */
        public AdvancementAPIBuilder triggers(Collection<? extends Trigger.TriggerBuilder> triggers) {
            if (this.triggers == null) this.triggers = new ArrayList<Trigger.TriggerBuilder>();
            this.triggers.addAll(triggers);
            return this;
        }

        /**
         * Remove every action.
         *
         * @return this object
         */
        public AdvancementAPIBuilder clearTriggers() {
            if (this.triggers != null) this.triggers.clear();

            return this;
        }

        /**
         * Create the advancement.
         *
         * @return the advancement, not registered yet
         */
        public AdvancementAPI build() {
            Set<Trigger.TriggerBuilder> triggers;
            switch (this.triggers == null ? 0 : this.triggers.size()) {
                case 0:
                    triggers = java.util.Collections.singleton(Trigger.builder(Trigger.TriggerType.IMPOSSIBLE, "default"));
                    break;
                case 1:
                    triggers = java.util.Collections.singleton(this.triggers.get(0));
                    break;
                default:
                    triggers = new java.util.LinkedHashSet<Trigger.TriggerBuilder>(this.triggers.size() < 1073741824
                                    ? 1 + this.triggers.size() + (this.triggers.size() - 3) / 3
                                    : Integer.MAX_VALUE);
                    triggers.addAll(this.triggers);
                    triggers = java.util.Collections.unmodifiableSet(triggers);
            }

            return new AdvancementAPI(id, parent, icon, background, title, description, frame, announce, toast, hidden, counter, triggers);
        }

        /** {@return the values of the builder} */
        public String toString() {
            return "io.chazza.advancementapi.AdvancementAPI.AdvancementAPIBuilder(id=" + this.id + ", parent=" + this.parent + ", icon="
                    + this.icon + ", background=" + this.background + ", title=" + this.title + ", description=" + this.description
                    + ", frame=" + this.frame + ", announce=" + this.announce + ", toast=" + this.toast + ", hidden=" + this.hidden
                    + ", counter=" + this.counter + ", triggers=" + this.triggers + ")";
        }
    }
}

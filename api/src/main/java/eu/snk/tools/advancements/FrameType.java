/*
 * Based on AdvancementAPI (io.chazza.advancementapi) by charliej, edited by GiansCode.
 * Modified for SNK France.
 *
 * TODO: check the license of the original project before publishing this file, see THIRD_PARTY_NOTICES.md.
 */

package eu.snk.tools.advancements;

import org.bukkit.Bukkit;

/** Shapes of the icon of an advancement. */
public enum FrameType {
    /** Square, for the ordinary advancements. */
    TASK("task"),
    /** Rounded. */
    GOAL("goal"),
    /** Star, with a special sound. */
    CHALLENGE("challenge");
    private String name;

    FrameType(String name) {
        this.name = name;
    }

    /**
     * Find a shape.
     *
     * @param frameType name of the shape, or {@code random}
     * @return the shape, {@link #TASK} if the name is unknown
     */
    public static FrameType getFromString(String frameType) {
        if (frameType.equalsIgnoreCase("random"))
            return FrameType.RANDOM();
        else
            try {
                return FrameType.valueOf(frameType);
            } catch (IllegalArgumentException e) {
                Bukkit.getLogger().info("[AdvancementAPI] Unknown FrameType given. Using default (TASK)");
                return FrameType.TASK;
            }
    }

    /**
     * Pick a random shape.
     *
     * @return the shape
     */
    public static FrameType RANDOM() {
        FrameType[] frameTypes = FrameType.values();
        return frameTypes[(int) (Math.random() * frameTypes.length)];
    }

    /** {@return the name used by Minecraft} */
    public String toString() {
        return name;
    }
}

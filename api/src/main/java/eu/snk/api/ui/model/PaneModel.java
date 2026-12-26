/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.model;

import org.bukkit.Material;

/** Decoration of a menu: the same item in several slots. */
public class PaneModel {
    final PaneSlots slots;
    final Material material;

    /**
     * Create a decoration.
     *
     * @param slots slots to fill
     * @param material material of the items
     */
    public PaneModel(PaneSlots slots, Material material) {
        this.slots = slots;
        this.material = material;
    }

    /** {@return the slots to fill} */
    public PaneSlots getSlots() {
        return slots;
    }

    /** {@return the material of the items} */
    public Material getMaterial() {
        return material;
    }

    /** Lists of slots to decorate. */
    public enum PaneSlots {
        /** Corners of a menu of five lines. */
        FIVE(0, 1, 7, 8, 9, 17, 27, 36, 37, 35, 43, 44);

        final int[] slots;

        PaneSlots(int... slots) {
            this.slots = slots;
        }

        /** {@return the numbers of the slots} */
        public int[] getSlots() {
            return slots;
        }
    }
}

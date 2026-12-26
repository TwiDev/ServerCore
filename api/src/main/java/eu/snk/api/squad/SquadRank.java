/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import eu.snk.api.lang.Lang;

/** Ranks of the members of a squad. */
public enum SquadRank {
    /** Leader. There is only one. */
    CHEF("DIAMOND_SWORD", Lang.get("squad-ranks.chef.name"), Lang.get("squad-ranks.chef.display-name"), 100, -1),
    /** Second in command. */
    MAJOR("GOLDEN_SWORD", Lang.get("squad-ranks.major.name"), Lang.get("squad-ranks.major.display-name"), 60, 4),
    /** Corporal. */
    CAPORAL("IRON_SWORD", Lang.get("squad-ranks.caporal.name"), Lang.get("squad-ranks.caporal.display-name"), 40, 3),
    /** Ordinary member. */
    MEMBER("STONE_SWORD", Lang.get("squad-ranks.member.name"), Lang.get("squad-ranks.member.display-name"), 20, 2),
    /** Guest. */
    INVITE("WOODEN_SWORD", Lang.get("squad-ranks.invite.name"), Lang.get("squad-ranks.invite.display-name"), 10, 1),
    /** Unknown rank. */
    UNDEFINED(null, "UNDEFINED", "UNDEFINED", 0, -1),
    /** Player whose request is not accepted yet. */
    WAITING(null, Lang.get("squad-ranks.waiting.name"), Lang.get("squad-ranks.waiting.display-name"), 0, -1);

    final String icon;
    final String clans, name;
    final int power, line;

    SquadRank(String icon, String clans, String name, int power, int line) {
        this.icon = icon;
        this.clans = clans;
        this.name = name;
        this.power = power;
        this.line = line;
    }

    /** {@return the line of the rank in the menu, -1 if it is not displayed} */
    public int getLine() {
        return line;
    }

    /** {@return the name displayed in the menu, with its color} */
    public String getClans() {
        return clans;
    }

    /** {@return power of the rank} */
    public int getPower() {
        return power;
    }

    /** {@return display name for itemstack} */
    public String getDisplayName() {
        return clans;
    }

    /** {@return material for itemstack} */
    public String getIcon() {
        return icon;
    }

    /** {@return the name, without color} */
    public String getName() {
        return name;
    }
}

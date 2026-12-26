/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.syncworld;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.player.Player;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_17_R1.CraftWorld;
import org.bukkit.event.entity.CreatureSpawnEvent;

/** Giant used to test the titans. */
public class TestTitan extends Giant {
    /**
     * Create a titan, without placing it in the world.
     *
     * @param w world of the titan
     * @param name not used yet
     * @param health not used yet
     * @param speed not used yet
     * @param damage not used yet
     * @param range not used yet
     * @param grief not used yet
     * @param projectile not used yet
     */
    public TestTitan(
            final World w, String name, float health, double speed, double damage, double range, boolean grief, boolean projectile) {
        super(EntityType.GIANT, ((CraftWorld) w).getHandle());
    }

    /** Make the titan attack the players. */
    protected void initPathfinder() {
        this.goalSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.5, true));
    }

    /**
     * Place the titan in the world.
     *
     * @param loc place of the titan
     * @return this object
     */
    public TestTitan spawn(final Location loc) {
        setPos(loc.getX(), loc.getY(), loc.getZ());
        ((CraftWorld) loc.getWorld()).getHandle().addEntity(this, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return this;
    }
}

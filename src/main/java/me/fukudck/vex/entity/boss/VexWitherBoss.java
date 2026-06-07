package me.fukudck.vex.entity.boss;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Duck interface implemented by the WitherBoss mixin so goal classes and the
 * wither skull mixin can read/influence the boss's overhauled state without
 * depending on mixin internals directly.
 */
public interface VexWitherBoss {

    WitherPhase vex$getPhase();

    /** Called whenever a hit (melee or skull) lands on something this wither attacked. */
    void vex$markDealtDamage();

    boolean vex$hasNoTarget();

    /** Fires a stronger, homing "blue" wither skull toward the given target. */
    void vex$performBlueRangedAttack(LivingEntity target);

    /** Fires a stronger, homing "blue" wither skull toward an arbitrary point. */
    void vex$performBlueRangedAttack(Vec3 targetPos);
}

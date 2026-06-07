package me.fukudck.vex.entity.boss;

/**
 * Duck interface implemented by the WitherSkull mixin and read by the
 * AbstractHurtingProjectile mixin to steer "blue" skulls toward their target mid-flight.
 */
public interface VexHomingProjectile {

    boolean vex$isHoming();

    void vex$setHoming(boolean homing);
}

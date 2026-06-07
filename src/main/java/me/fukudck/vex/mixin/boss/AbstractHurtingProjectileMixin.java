package me.fukudck.vex.mixin.boss;

import me.fukudck.vex.entity.boss.VexHomingProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets projectiles flagged via {@link VexHomingProjectile} (the boss's "blue" wither skulls)
 * curve toward their owner's current target mid-flight.
 */
@Mixin(AbstractHurtingProjectile.class)
public abstract class AbstractHurtingProjectileMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void vex$steerTowardTarget(CallbackInfo ci) {
        AbstractHurtingProjectile self = (AbstractHurtingProjectile) (Object) this;
        if (!(self instanceof VexHomingProjectile homing) || !homing.vex$isHoming()) {
            return;
        }
        Entity owner = self.getOwner();
        if (!(owner instanceof Mob mobOwner)) {
            return;
        }
        LivingEntity target = mobOwner.getTarget();
        if (target == null) {
            return;
        }
        Vec3 toTarget = target.getEyePosition().subtract(self.position());
        if (toTarget.lengthSqr() < 1.0e-4) {
            return;
        }
        Vec3 current = self.getDeltaMovement();
        Vec3 desired = toTarget.normalize().scale(current.length());
        self.setDeltaMovement(current.lerp(desired, 0.1));
    }
}

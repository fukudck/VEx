package me.fukudck.vex.mixin.boss;

import me.fukudck.vex.entity.boss.VexHomingProjectile;
import me.fukudck.vex.entity.boss.VexWitherBoss;
import me.fukudck.vex.mixin.accessor.EntityAccessor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a "blue"/homing variant flag to wither skulls: such skulls hit harder, steer toward
 * their target mid-flight (see {@link AbstractHurtingProjectileMixin}), and notify their
 * owning wither when they land a hit so it can regenerate health from dealing damage.
 */
@Mixin(WitherSkull.class)
public abstract class WitherSkullMixin implements VexHomingProjectile {

    @Unique
    private static final EntityDataAccessor<Boolean> VEX_HOMING =
            SynchedEntityData.defineId(WitherSkull.class, EntityDataSerializers.BOOLEAN);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void vex$defineHomingData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(VEX_HOMING, false);
    }

    @Unique
    private SynchedEntityData vex$entityData() {
        return ((EntityAccessor) (Object) this).vex$getEntityData();
    }

    @Override
    public boolean vex$isHoming() {
        return this.vex$entityData().get(VEX_HOMING);
    }

    @Override
    public void vex$setHoming(boolean homing) {
        this.vex$entityData().set(VEX_HOMING, homing);
    }

    @Redirect(
            method = "onHitEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean vex$onSkullHitEntity(Entity entity, ServerLevel level, DamageSource source, float damage) {
        float actualDamage = this.vex$isHoming() ? damage * 1.5f : damage;
        boolean wasHurt = entity.hurtServer(level, source, actualDamage);
        if (wasHurt) {
            Entity owner = ((WitherSkull) (Object) this).getOwner();
            if (owner instanceof VexWitherBoss vexBoss) {
                vexBoss.vex$markDealtDamage();
            }
        }
        return wasHurt;
    }
}

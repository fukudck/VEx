package me.fukudck.vex.mixin.boss;

import me.fukudck.vex.entity.boss.VexHomingProjectile;
import me.fukudck.vex.entity.boss.VexWitherBoss;
import me.fukudck.vex.entity.boss.WitherPhase;
import me.fukudck.vex.entity.boss.goal.WitherBossCombatGoal;
import me.fukudck.vex.entity.boss.goal.WitherSummonSkeletonsGoal;
import me.fukudck.vex.mixin.accessor.MobAccessor;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Overhauls the vanilla Wither into a six-phase boss fight: bumped stats, layered
 * special attacks driven from {@link WitherBossCombatGoal}, occasional Wither Skeleton
 * reinforcements, reworked projectile-immunity/regen rules and an enriched spawn sequence.
 */
@Mixin(WitherBoss.class)
public abstract class WitherBossMixin implements VexWitherBoss {

    @Shadow public abstract int getInvulnerableTicks();

    @Unique
    private WitherPhase vex$phase = WitherPhase.HOVER;

    @Unique
    private int vex$lastDamageDealtTick = Integer.MIN_VALUE / 2;

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void vex$boostAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        AttributeSupplier.Builder builder = cir.getReturnValue();
        builder.add(Attributes.MAX_HEALTH, 300.0).add(Attributes.ARMOR, 8.0);
        cir.setReturnValue(builder);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void vex$addBossGoals(CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;
        GoalSelector goalSelector = ((MobAccessor) self).vex$getGoalSelector();
        // Priority 1 outranks vanilla's RangedAttackGoal (priority 2): our combat goal
        // takes over both positioning and ranged attacks once it has a target.
        goalSelector.addGoal(1, new WitherBossCombatGoal(self));
        goalSelector.addGoal(8, new WitherSummonSkeletonsGoal(self));
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"))
    private void vex$onCustomServerAiStepStart(ServerLevel level, CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;
        this.vex$phase = WitherPhase.fromHealthRatio(self.getHealth() / self.getMaxHealth());
        if (this.getInvulnerableTicks() > 0) {
            this.vex$spawnAnimationFlair(level);
        }
    }

    @Unique
    private void vex$spawnAnimationFlair(ServerLevel level) {
        WitherBoss self = (WitherBoss) (Object) this;
        if (self.tickCount % 5 == 0) {
            double progress = 1.0 - this.getInvulnerableTicks() / 220.0;
            double radius = 1.5 + progress * 4.0;
            for (int i = 0; i < 12; i++) {
                double angle = (i / 12.0 + progress) * Math.PI * 2.0;
                double x = self.getX() + Math.cos(angle) * radius;
                double z = self.getZ() + Math.sin(angle) * radius;
                level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.5f, 0.1f, 0.6f),
                        x, self.getY() + 0.2, z, 1, 0.0, 0.0, 0.0, 0.0);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        x, self.getY() + 0.2, z, 1, 0.0, 0.05, 0.0, 0.01);
            }
        }
        if (self.tickCount % 30 == 0) {
            level.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.WITHER_AMBIENT,
                    SoundSource.HOSTILE, 1.5f, 0.6f + self.tickCount / 880.0f);
        }
    }

    @Redirect(
            method = "customServerAiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;heal(F)V", ordinal = 1)
    )
    private void vex$conditionalRegen(WitherBoss self, float amount) {
        boolean dealtDamageRecently = self.tickCount - this.vex$lastDamageDealtTick <= 100;
        if (self.getTarget() == null || dealtDamageRecently) {
            self.heal(amount);
        }
    }

    @Redirect(
            method = "hurtServer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;isPowered()Z")
    )
    private boolean vex$noProjectileImmunity(WitherBoss self) {
        return false;
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float vex$reduceArrowDamageWhenWeakened(float damage, ServerLevel level, net.minecraft.world.damagesource.DamageSource source) {
        WitherBoss self = (WitherBoss) (Object) this;
        Entity directEntity = source.getDirectEntity();
        if (directEntity instanceof AbstractArrow && self.getHealth() <= self.getMaxHealth() / 2.0f) {
            return damage * 0.5f;
        }
        return damage;
    }

    // ----------------------------------------------------------------------
    // VexWitherBoss
    // ----------------------------------------------------------------------

    @Override
    public WitherPhase vex$getPhase() {
        return this.vex$phase;
    }

    @Override
    public void vex$markDealtDamage() {
        this.vex$lastDamageDealtTick = ((WitherBoss) (Object) this).tickCount;
    }

    @Override
    public boolean vex$hasNoTarget() {
        return ((WitherBoss) (Object) this).getTarget() == null;
    }

    @Override
    public void vex$performBlueRangedAttack(LivingEntity target) {
        this.vex$performBlueRangedAttack(new Vec3(target.getX(), target.getY() + target.getEyeHeight() * 0.5, target.getZ()));
    }

    @Override
    public void vex$performBlueRangedAttack(Vec3 targetPos) {
        WitherBoss self = (WitherBoss) (Object) this;
        if (!self.isSilent()) {
            self.level().levelEvent(null, 1024, self.blockPosition(), 0);
        }
        Vec3 origin = new Vec3(self.getX(), self.getY() + self.getBbHeight() * 0.5, self.getZ());
        Vec3 direction = targetPos.subtract(origin);
        if (direction.lengthSqr() < 1.0e-4) {
            direction = new Vec3(0.0, 0.0, 1.0);
        }
        WitherSkull skull = new WitherSkull(self.level(), self, direction.normalize());
        skull.setOwner(self);
        skull.setPos(origin.x, origin.y, origin.z);
        ((VexHomingProjectile) skull).vex$setHoming(true);
        self.level().addFreshEntity(skull);
    }
}

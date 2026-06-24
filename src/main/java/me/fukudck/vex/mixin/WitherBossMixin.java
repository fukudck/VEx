package me.fukudck.vex.mixin;

import me.fukudck.vex.entity.wither.PolymerWitherEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherBoss.class)
public abstract class WitherBossMixin {
    @Inject(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void vex$flyUpToChasePlayer(CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;

        if (!(self instanceof PolymerWitherEntity mob)) {
            return;
        }

        if(!mob.isNoAi() && mob.getChargeTime() <= 0 && mob.getSlamTime() <= 0 && mob.getInvulnerableTicks() <= 0 && mob.getTarget() instanceof LivingEntity target) {
            double speedMultiplier = mob.distanceTo(target) > 12 ? (target.isFallFlying() ? 3.2d : 1.7d) : 1.1d;
            double yVelocity = Math.abs(mob.getDeltaMovement().y);
            mob.setDeltaMovement(mob.getDeltaMovement().x() * speedMultiplier, (target.getY() > mob.getEyeY() ? yVelocity : -yVelocity) * (Math.abs(target.getY() - mob.getEyeY()) > 8 ? 2.8d : 1.2d), mob.getDeltaMovement().z() * speedMultiplier);
            mob.getLookControl().setLookAt(target);
            mob.lookAt(target, 30f, 30f);
        }
        if(mob.getInvulnerableTicks() > 0) mob.setDeltaMovement(Vec3.ZERO);
    }

    @Inject(method = "performRangedAttack(ILnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true)
    private void vex$performRangedAttack(int headIndex, LivingEntity target, CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;
        if (!(self instanceof PolymerWitherEntity mob)) return;
        if (mob.handleRangedAttackHead(headIndex, target)) ci.cancel();
    }

    @Inject(method = "performRangedAttack(IDDDZ)V", at = @At("HEAD"), cancellable = true)
    private void vex$trackBlueSkull(int headIndex, double targetX, double targetY, double targetZ, boolean charged, CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;
        if (!(self instanceof PolymerWitherEntity mob)) return;
        if (mob.shouldCancelRangedAttack()) {
            ci.cancel();
            return;
        }
        mob.setBlue(charged);
    }
}

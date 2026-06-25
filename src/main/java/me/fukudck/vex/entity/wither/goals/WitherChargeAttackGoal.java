package me.fukudck.vex.entity.wither.goals;

import me.fukudck.vex.entity.wither.PolymerWitherEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;

import java.util.EnumSet;

public class WitherChargeAttackGoal extends Goal {
    private final PolymerWitherEntity mob;
    private int chargeCounter = 0;
    private int chargeCooldown = 0;
    private int chargeTime = 0;
    private Vec2 dashDirection = new Vec2(0,0);

    public WitherChargeAttackGoal(PolymerWitherEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return mob.getHealth() < mob.getMaxHealth() * 0.5f && mob.getTarget() != null && mob.getInvulnerableTicks() <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getSlamTime() <= 0 && (mob.getHealth() < mob.getMaxHealth() * 0.5f && mob.getTarget() != null) || chargeTime > 0 || mob.getChargeTime() > 0;
    }

    @Override
    public boolean isInterruptable() {
        return (mob.getHealth() > mob.getMaxHealth() * 0.5f || mob.getTarget() == null) && chargeTime <= 0 && mob.getChargeTime() <= 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        mob.setDeltaMovement(0, -1d, 0d);
        mob.getNavigation().stop();
        chargeCooldown = 45;
        chargeCounter = 0;
        chargeTime = 0;
        mob.setChargeTime(chargeTime);
    }

    @Override
    public void stop() {
        chargeCooldown = 275;
        chargeCounter = 0;
        chargeTime = 0;
        mob.setChargeTime(chargeTime);
    }

    @Override
    public void tick() {
        int i = mob.getChargeTime();
        if(chargeTime != i) chargeTime = i;
        if(mob.isEnraged()) chargeCooldown--;
        if(chargeCooldown > 0) chargeCooldown--;
        else if(mob.getTarget() instanceof LivingEntity target) {
            mob.getNavigation().stop();
            mob.stopInPlace();
            chargeTime++;
            if(chargeTime < 20) {
                if(chargeTime == 1) {
                    mob.playSound(SoundEvents.WITHER_SPAWN, 3f, mob.getVoicePitch());
                    dashDirection = new Vec2((float)(target.position().x() - target.getDeltaMovement().x() * 2.5d), (float)(target.position().z() - target.getDeltaMovement().z() * 2.5d)).add(new Vec2(-(float)mob.position().x(), -(float)mob.position().z())).normalized();
                }
                mob.setDeltaMovement(-dashDirection.x * 0.75d, (double)Math.signum((float)(target.position().y() - mob.position().y())) * 0.75d, -dashDirection.y * 0.75d);
                mob.yRotO = mob.yBodyRotO = mob.yBodyRot = (float)Math.atan2(dashDirection.y, dashDirection.x);
            }
            else if(chargeTime < 25) {
                if(chargeTime == 20) mob.playSound(SoundEvents.WITHER_BREAK_BLOCK, 3f, mob.getVoicePitch());
                mob.level().explode(mob, mob.damageSources().explosion(mob, mob), new ExplosionDamageCalculator(), mob.position(), 2f, false, Level.ExplosionInteraction.MOB);
                mob.setDeltaMovement(dashDirection.x * 4.5d, 0d, dashDirection.y * 4.5d);
                mob.yRotO = mob.yBodyRotO = mob.yBodyRot = (float)Math.atan2(dashDirection.y, dashDirection.x);
                if(mob.distanceTo(target) <= 4) target.hurtServer((ServerLevel) mob.level(),mob.damageSources().mobAttack(mob), 15f);
            }
            else {
                mob.setDeltaMovement(0, 0, 0);
                if(mob.level().getDifficulty().getId() < 3 || mob.getHealth() > mob.getMaxHealth() * 0.3333f || ++chargeCounter % 2 == 0) chargeCooldown = 275;
                chargeTime = chargeCooldown > 0 ? 0 : 10;
                dashDirection = new Vec2((float)(target.position().x() - target.getDeltaMovement().x() * 2.5d), (float)(target.position().z() - target.getDeltaMovement().z() * 2.5d)).add(new Vec2(-(float)mob.position().x(), -(float)mob.position().z())).normalized();
            }
            mob.getLookControl().setLookAt(mob.position().x() + dashDirection.x, mob.position().y(), mob.position().z() + dashDirection.y, 180, 180);
        }
        else chargeCounter = 0;
        mob.setChargeTime(mob.getTarget() == null ? 0 : chargeTime);
    }
}

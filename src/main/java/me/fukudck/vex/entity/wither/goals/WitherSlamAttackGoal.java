package me.fukudck.vex.entity.wither.goals;

import me.fukudck.vex.entity.wither.PolymerWitherEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class WitherSlamAttackGoal  extends Goal {

    private final PolymerWitherEntity mob;
    private int slamCooldown = 0;
    private int slamTime = 0;
    private Vec3 slamTo = Vec3.ZERO;

    public WitherSlamAttackGoal(PolymerWitherEntity mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        return mob.getChargeTime() <= 0 && mob.getHealth() < mob.getMaxHealth() * 0.8333f && mob.getTarget() != null && mob.getInvulnerableTicks() <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getChargeTime() <= 0 && (mob.getHealth() < mob.getMaxHealth() * 0.8333f && mob.getTarget() != null) || slamTime > 0 || mob.getSlamTime() > 0;
    }

    @Override
    public boolean isInterruptable() {
        return mob.getChargeTime() > 0 && ((mob.getHealth() > mob.getMaxHealth() * 0.8333f || mob.getTarget() == null) && slamTime <= 0 && mob.getSlamTime() <= 0);
    }

    @Override
    public void start() {
        mob.getNavigation().stop();
        slamCooldown = mob.getHealth() < mob.getMaxHealth() * 0.1666f ? 35 : 105;
        slamTime = 0;
        mob.setSlamTime(slamTime);
    }

    @Override
    public void stop() {
        slamCooldown = 165;
        slamTime = 0;
        mob.setSlamTime(slamTime);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        int i = mob.getSlamTime();
        if(slamTime != i) slamTime = i;
        if(mob.isEnraged()) slamCooldown--;
        if(slamCooldown > 0) slamCooldown--;
        else if(mob.getTarget() instanceof LivingEntity target) {
            mob.getNavigation().stop();
            mob.stopInPlace();
            slamTime++;
            if(slamTime < 20) {
                if(slamTime == 1) {
                    mob.playSound(SoundEvents.TNT_PRIMED,3f, mob.getVoicePitch());
                    setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
                }
                mob.setDeltaMovement(-mob.getDeltaMovement().x(), Math.min(mob.getDeltaMovement().y(), 0) + (mob.getHealth() < mob.getMaxHealth() * 0.5f ? 0.8d : 0.5d), -mob.getDeltaMovement().z());
                mob.getLookControl().setLookAt(target);
            }
            else if(!mob.onGround() && slamTime < 50) {
                if(slamTime == 20) {
                    mob.playSound(SoundEvents.BREEZE_WHIRL, 3f, mob.getVoicePitch());
                    slamTo = (target.position().subtract(target.getDeltaMovement().multiply(4d, 4d, 4d))).subtract(mob.position()).normalize().multiply(2.5d, 2.5d, 2.5d);
                }
                mob.setDeltaMovement(slamTo);
                mob.yRotO = mob.yBodyRotO = mob.yBodyRot = (float)Math.atan2(slamTo.z(), slamTo.x());
            }
            else if(slamTime > 100) {
                slamTime = 0;
                slamCooldown = 165;
                getFlags().clear();
            }
            else if(slamTime > 50) mob.setDeltaMovement(0d, -0.2d, 0d);
            else {
                mob.level().explode(mob, mob.damageSources().explosion(mob, mob), new ExplosionDamageCalculator(), mob.position(), 2f, false, Level.ExplosionInteraction.MOB);
                if(mob.level().getDifficulty().getId() > 1 || mob.getHealth() < mob.getMaxHealth() * 0.3333f) {
                    AreaEffectCloud aoe = new AreaEffectCloud(mob.level(), mob.position().x(), mob.position().y(), mob.position().z());
                    aoe.setOwner(mob);
                    aoe.setDuration(60);
                    aoe.setCustomParticle(ParticleTypes.SMOKE);
                    aoe.setRadius(0.5f);
                    aoe.setPos(mob.position());
                    aoe.setRadiusPerTick(0.1f);
                    aoe.setRadiusOnUse(0.1f);
                    aoe.setPotionContents(new PotionContents(Potions.HARMING));
                    mob.level().addFreshEntity(aoe);
                }
                if(mob.getHealth() < mob.getMaxHealth() * 0.1666f) {
                    slamTime = 0;
                    slamCooldown = 155;
                    getFlags().clear();
                }
                else slamTime = 50;
            }
        }
        mob.setSlamTime(mob.getTarget() == null ? 0 : slamTime);
    }
}

package me.fukudck.vex.entity.wither.goals;

import me.fukudck.vex.entity.wither.PolymerWitherEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec2;

public class WitherStrafeShootGoal  extends Goal {
    private final PolymerWitherEntity mob;
    private int strafingTime = 0;

    public WitherStrafeShootGoal(PolymerWitherEntity mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        return mob.getSlamTime() <= 0 && mob.getHealth() > mob.getMaxHealth() * 0.5f && mob.getTarget() != null && mob.getInvulnerableTicks() <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getSlamTime() <= 0 && mob.getHealth() > mob.getMaxHealth() * 0.5f && mob.getTarget() != null;
    }

    @Override
    public boolean isInterruptable() {
        return mob.getSlamTime() > 0 || mob.getHealth() <= mob.getMaxHealth() * 0.5f || mob.getTarget() == null;
    }

    @Override
    public void stop() {
        mob.setDeltaMovement(0, -1d, 0d);
    }
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if(mob.getHealth() > mob.getMaxHealth() * 0.5f && mob.getTarget() instanceof LivingEntity target) {
            mob.getNavigation().stop();
            mob.stopInPlace();
            mob.lookAt(target, 60f, 60f);
            mob.getLookControl().setLookAt(target, 90f, 90f);
            mob.getMoveControl().strafe(1f, 0f);
            Vec2 strafeMovement = new Vec2((float)target.position().x(), (float)target.position().z()).add(new Vec2(-(float)mob.position().x(), -(float)mob.position().z())).normalized().scale(0.4f);
            mob.yRotO = mob.yBodyRotO = mob.yBodyRot = (float)Math.atan2(strafeMovement.y, strafeMovement.x);
            if(target.distanceTo(mob) < 12) strafeMovement = strafeMovement.scale(-1f);
            else if(strafingTime != 0 && ((mob.level().getDifficulty().getId() > 1 && mob.getHealth() < mob.getMaxHealth() * 0.6666f) || mob.isEnraged()) ) {
                if(strafingTime > 0) strafingTime--;
                else strafingTime++;
                double rotationAmount = Math.signum(strafingTime) * Math.PI / 2;
                strafeMovement = new Vec2(strafeMovement.x * (float)Math.cos(rotationAmount) - strafeMovement.y * (float)Math.sin(rotationAmount), strafeMovement.x * (float)Math.sin(rotationAmount) + strafeMovement.y * (float)Math.cos(rotationAmount));
            }
            else if(mob.getRandom().nextBoolean()) strafingTime = mob.getRandom().nextIntBetweenInclusive(-100, 100);
            mob.setDeltaMovement(strafeMovement.x, Math.signum(target.position().y() + 6 - mob.position().y()) * 0.4d, strafeMovement.y);
        }
        else strafingTime = 0;
    }

}

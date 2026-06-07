package me.fukudck.vex.entity.boss.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * Periodically calls in Wither Skeleton reinforcements while the boss is in combat.
 */
public class WitherSummonSkeletonsGoal extends Goal {

    private static final int MIN_COOLDOWN = 30 * 20;
    private static final int MAX_COOLDOWN = 60 * 20;

    private final WitherBoss wither;
    private int cooldown;

    public WitherSummonSkeletonsGoal(WitherBoss wither) {
        this.wither = wither;
        this.cooldown = MIN_COOLDOWN;
        this.setFlags(EnumSet.noneOf(Flag.class));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.wither.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        return true;
    }

    @Override
    public void start() {
        Level level = this.wither.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int amount = 1 + this.wither.getRandom().nextInt(2);
        for (int i = 0; i < amount; i++) {
            double angle = this.wither.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 3.0 + this.wither.getRandom().nextDouble() * 3.0;
            BlockPos pos = this.wither.blockPosition().offset(
                    (int) Math.round(Math.cos(angle) * radius),
                    0,
                    (int) Math.round(Math.sin(angle) * radius)
            );
            WitherSkeleton skeleton = EntityType.WITHER_SKELETON.create(level, EntitySpawnReason.MOB_SUMMONED);
            if (skeleton == null) {
                continue;
            }
            skeleton.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.wither.getYRot(), 0.0f);
            skeleton.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
            skeleton.setTarget(this.wither.getTarget());
            level.addFreshEntity(skeleton);
        }
        this.cooldown = MIN_COOLDOWN + this.wither.getRandom().nextInt(MAX_COOLDOWN - MIN_COOLDOWN);
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }
}

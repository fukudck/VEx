package me.fukudck.vex.entity.boss.goal;

import me.fukudck.vex.VEx;
import me.fukudck.vex.entity.boss.VexWitherBoss;
import me.fukudck.vex.entity.boss.WitherPhase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Replaces the vanilla {@code RangedAttackGoal} entirely: it owns the wither's combat
 * positioning (the "phase 1" hover/follow/retreat behaviour) as well as every
 * health-gated special attack (slam, strafe + blue skulls, dash, double dash) and the
 * baseline ranged skull fire. Picking one goal to own movement+attack avoids fighting
 * the vanilla goal-selector flag system across many small goals.
 */
public class WitherBossCombatGoal extends Goal {

    private enum Action {
        NONE,
        SLAM_RISE,
        SLAM_DIVE,
        SLAM_RECOVER,
        STRAFE,
        DASH_CHARGE,
        DASH,
        DASH_RECOVER
    }

    private static final double FOLLOW_DISTANCE = 24.0;
    private static final double RETREAT_DISTANCE = 10.0;
    private static final double HOLD_DISTANCE = 16.0;

    private final WitherBoss wither;
    private final VexWitherBoss vex;

    private LivingEntity target;
    private Action action = Action.NONE;
    private int actionTimer;
    private int attackCooldown;
    private int baselineFireTimer;
    private int dashesQueued;

    private Vec3 actionStart;
    private Vec3 actionEnd;
    private double strafeAngle;
    private int strafeFireTimer;

    public WitherBossCombatGoal(WitherBoss wither) {
        this.wither = wither;
        this.vex = (VexWitherBoss) wither;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.wither.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.target.isAlive() && (this.action != Action.NONE || this.canUse());
    }

    @Override
    public void start() {
        this.target = this.wither.getTarget();
        this.action = Action.NONE;
        this.actionTimer = 0;
        this.attackCooldown = 60;
        this.baselineFireTimer = 20;
        this.dashesQueued = 0;
        this.strafeAngle = this.wither.getRandom().nextDouble() * Math.PI * 2.0;
    }

    @Override
    public void stop() {
        this.target = null;
        this.action = Action.NONE;
        this.wither.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.target == null || !this.target.isAlive()) {
            return;
        }
        this.target = this.wither.getTarget() != null ? this.wither.getTarget() : this.target;
        this.wither.getLookControl().setLookAt(this.target, 30.0f, 30.0f);

        WitherPhase phase = this.vex.vex$getPhase();
        switch (this.action) {
            case NONE -> this.tickIdle(phase);
            case SLAM_RISE -> this.tickSlamRise();
            case SLAM_DIVE -> this.tickSlamDive();
            case SLAM_RECOVER -> this.tickRecover(20, phase);
            case STRAFE -> this.tickStrafe(phase);
            case DASH_CHARGE -> this.tickDashCharge();
            case DASH -> this.tickDash();
            case DASH_RECOVER -> this.tickDashRecover(phase);
        }
    }

    // ----------------------------------------------------------------------
    // Idle / phase-1 hover positioning + baseline skull fire
    // ----------------------------------------------------------------------

    private void tickIdle(WitherPhase phase) {
        VEx.LOGGER.info("Boss: idle");
        this.hoverTowardTarget();

        if (this.baselineFireTimer-- <= 0) {
            this.baselineFireTimer = 30 + this.wither.getRandom().nextInt(30);
            if (phase.isAtLeast(WitherPhase.DOUBLE_DASH) && this.wither.getRandom().nextFloat() < 0.35f) {
                VEx.LOGGER.info("vex$performBlueRangedAttack");
//                this.vex.vex$performBlueRangedAttack(this.target);
            } else {
                this.wither.performRangedAttack(this.target, 1.0f);
            }
        }

        if (this.attackCooldown > 0) {
            this.attackCooldown--;
            return;
        }
        this.beginNextAction(phase);
    }

    private void hoverTowardTarget() {
        double distSqr = this.wither.distanceToSqr(this.target);
        Vec3 from = this.wither.position();
        Vec3 to = this.target.position();
        Vec3 wanted;
        if (distSqr > FOLLOW_DISTANCE * FOLLOW_DISTANCE) {
            wanted = from.add(to.subtract(from).normalize().scale(4.0));
        } else if (distSqr < RETREAT_DISTANCE * RETREAT_DISTANCE) {
            wanted = from.add(from.subtract(to).normalize().scale(4.0));
        } else {
            wanted = from.add(to.subtract(from).normalize().scale(Math.sqrt(distSqr) - HOLD_DISTANCE));
        }
        double y = Mth.clamp(wanted.y, to.y - 2.0, to.y + 12.0);
        this.wither.getMoveControl().setWantedPosition(wanted.x, y, wanted.z, 1.0);
    }

    private void beginNextAction(WitherPhase phase) {
        List<Action> options = new ArrayList<>();
        if (phase.isAtLeast(WitherPhase.SLAM)) {
            options.add(Action.SLAM_RISE);
        }
        if (phase.isAtLeast(WitherPhase.STRAFE)) {
            options.add(Action.STRAFE);
        }
        if (phase.isAtLeast(WitherPhase.DASH)) {
            options.add(Action.DASH_CHARGE);
            options.add(Action.DASH_CHARGE);
        }
        if (options.isEmpty()) {
            this.attackCooldown = 60;
            return;
        }

        this.action = options.get(this.wither.getRandom().nextInt(options.size()));
        this.actionTimer = 0;

        switch (this.action) {
            case SLAM_RISE -> this.startSlam();
            case STRAFE -> this.startStrafe();
            case DASH_CHARGE -> this.startDashSequence(phase);
            default -> {}
        }
    }

    private void scheduleNextActionCooldown(WitherPhase phase) {
        this.action = Action.NONE;
        this.actionTimer = 0;
        if (phase.isAtLeast(WitherPhase.CHAOS)) {
            this.attackCooldown = 0;
            this.beginNextAction(phase);
        } else {
            this.attackCooldown = 80 + this.wither.getRandom().nextInt(120);
        }
    }

    private void tickRecover(int duration, WitherPhase phase) {
        VEx.LOGGER.info("Boss: SLAM_RECOVER");
        this.wither.getMoveControl().setWantedPosition(this.wither.getX(), this.wither.getY(), this.wither.getZ(), 1.0);
        if (++this.actionTimer >= duration) {
            this.scheduleNextActionCooldown(phase);
        }
    }

    // ----------------------------------------------------------------------
    // Slanted slam attack
    // ----------------------------------------------------------------------

    private static final int SLAM_RISE_TICKS = 25;
    private static final int SLAM_DIVE_TICKS = 14;

    private void startSlam() {
        Vec3 above = this.target.position().add(
                (this.wither.getRandom().nextBoolean() ? 1 : -1) * 6.0,
                10.0,
                (this.wither.getRandom().nextBoolean() ? 1 : -1) * 6.0
        );
        this.actionStart = this.wither.position();
        this.actionEnd = above;
    }

    private void tickSlamRise() {
        VEx.LOGGER.info("Boss: slamRise");
        double progress = Mth.clamp((double) this.actionTimer / SLAM_RISE_TICKS, 0.0, 1.0);
        Vec3 pos = this.actionStart.lerp(this.actionEnd, progress);
        this.wither.setPos(pos.x, pos.y, pos.z);
        this.wither.setDeltaMovement(Vec3.ZERO);
        this.wither.level().broadcastEntityEvent(this.wither, (byte) 0);
        if (++this.actionTimer >= SLAM_RISE_TICKS) {
            this.actionStart = this.wither.position();
            this.actionEnd = this.target.position();
            this.actionTimer = 0;
            this.action = Action.SLAM_DIVE;
        }
    }

    private void tickSlamDive() {
        VEx.LOGGER.info("Boss: SLAM_DIVE");
        double progress = Mth.clamp((double) (this.actionTimer + 1) / SLAM_DIVE_TICKS, 0.0, 1.0);
        Vec3 pos = this.actionStart.lerp(this.actionEnd, progress);
        this.wither.setPos(pos.x, pos.y, pos.z);
        this.wither.setDeltaMovement(Vec3.ZERO);

        boolean reachedEnd = ++this.actionTimer >= SLAM_DIVE_TICKS;
        boolean hitGround = !this.wither.level().getBlockState(this.wither.blockPosition().below()).isAir()
                && this.wither.onGround();
        if (reachedEnd || hitGround) {
            this.slamImpact();
            this.action = Action.SLAM_RECOVER;
            this.actionTimer = 0;
        }
    }

    private void slamImpact() {
        Level level = this.wither.level();
        Vec3 pos = this.wither.position();
        if (level instanceof ServerLevel serverLevel) {
            this.dealAreaDamage(pos, 2.5, 8.0f);

            if (serverLevel.getGameRules().get(GameRules.MOB_GRIEFING).booleanValue()) {
                level.explode(this.wither, pos.x, pos.y, pos.z, 3.0f, false, Level.ExplosionInteraction.MOB);
            } else {
                level.explode(this.wither, pos.x, pos.y, pos.z, 3.0f, false, Level.ExplosionInteraction.NONE);
            }

            if (level.getDifficulty() == Difficulty.HARD) {
                AreaEffectCloud pool = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
                pool.setOwner(this.wither);
                pool.setRadius(3.0f);
                pool.setDuration(100);
                pool.setRadiusPerTick(-3.0f / 100.0f);
                pool.setWaitTime(10);
                pool.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1));
                level.addFreshEntity(pool);
            }
        }
    }

    // ----------------------------------------------------------------------
    // Strafing + blue skulls
    // ----------------------------------------------------------------------

    private static final int STRAFE_DURATION = 140;
    private static final double STRAFE_RADIUS = 11.0;

    private void startStrafe() {
        this.strafeFireTimer = 20;
    }

    private void tickStrafe(WitherPhase phase) {
        VEx.LOGGER.info("Boss: STRAFE");
        this.strafeAngle += 0.06;
        Vec3 center = this.target.position();
        double x = center.x + Math.cos(this.strafeAngle) * STRAFE_RADIUS;
        double z = center.z + Math.sin(this.strafeAngle) * STRAFE_RADIUS;
        double y = center.y + 4.0;
        this.wither.getMoveControl().setWantedPosition(x, y, z, 1.0);

        int fireInterval = phase.isAtLeast(WitherPhase.DOUBLE_DASH) ? 24 : 36;
        if (this.strafeFireTimer-- <= 0) {
            this.strafeFireTimer = fireInterval;
            VEx.LOGGER.info("vex$performBlueRangedAttack");
//            this.vex.vex$performBlueRangedAttack(this.target);
        }

        if (++this.actionTimer >= STRAFE_DURATION) {
            this.scheduleNextActionCooldown(phase);
        }
    }

    // ----------------------------------------------------------------------
    // Bedrock-Wither-like dash
    // ----------------------------------------------------------------------

    private static final int DASH_CHARGE_TICKS = 16;
    private static final int DASH_TICKS = 10;
    private static final double DASH_OVERSHOOT = 6.0;

    private void startDashSequence(WitherPhase phase) {
        this.dashesQueued = phase.isAtLeast(WitherPhase.DOUBLE_DASH) ? 2 : 1;
        this.queueDashCharge();
    }

    private void queueDashCharge() {
        this.action = Action.DASH_CHARGE;
        this.actionTimer = 0;
        this.actionStart = this.wither.position();
    }

    private void tickDashCharge() {
        VEx.LOGGER.info("Boss: DASH_CHARGE");
        this.wither.getMoveControl().setWantedPosition(this.wither.getX(), this.wither.getY(), this.wither.getZ(), 1.0);
        this.wither.level().addParticle(ParticleTypes.SMOKE,
                this.wither.getX(), this.wither.getY() + 1.0, this.wither.getZ(), 0.0, 0.05, 0.0);
        if (++this.actionTimer >= DASH_CHARGE_TICKS) {
            this.actionStart = this.wither.position();
            Vec3 toTarget = this.target.position().subtract(this.actionStart);
            if (toTarget.lengthSqr() < 1.0e-4) {
                toTarget = new Vec3(1.0, 0.0, 0.0);
            }
            this.actionEnd = this.actionStart.add(toTarget.normalize().scale(toTarget.length() + DASH_OVERSHOOT));
            this.actionTimer = 0;
            this.action = Action.DASH;
        }
    }

    private void tickDash() {
        VEx.LOGGER.info("Boss: DASH");
        double progress = Mth.clamp((double) (this.actionTimer + 1) / DASH_TICKS, 0.0, 1.0);
        Vec3 pos = this.actionStart.lerp(this.actionEnd, progress);
        this.wither.setPos(pos.x, pos.y, pos.z);
        this.wither.setDeltaMovement(Vec3.ZERO);

        Level level = this.wither.level();
        this.dealAreaDamage(pos, 2.0, 6.0f);
        if (level instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING).booleanValue()) {
            level.explode(this.wither, pos.x, pos.y, pos.z, 1.6f, false, Level.ExplosionInteraction.MOB);
        }

        if (++this.actionTimer >= DASH_TICKS) {
            this.action = Action.DASH_RECOVER;
            this.actionTimer = 0;
        }
    }

    private void tickDashRecover(WitherPhase phase) {
        VEx.LOGGER.info("Boss: DASH_RECOVER");
        this.wither.getMoveControl().setWantedPosition(this.wither.getX(), this.wither.getY(), this.wither.getZ(), 1.0);
        if (++this.actionTimer >= 14) {
            this.dashesQueued--;
            if (this.dashesQueued > 0) {
                this.queueDashCharge();
            } else {
                this.scheduleNextActionCooldown(phase);
            }
        }
    }

    // ----------------------------------------------------------------------
    // Shared helpers
    // ----------------------------------------------------------------------

    private void dealAreaDamage(Vec3 center, double radius, float damage) {
        Level level = this.wither.level();
        if (level.isClientSide()) {
            return;
        }
        for (Entity entity : level.getEntities(this.wither, this.wither.getBoundingBox().inflate(radius))) {
            if (entity instanceof LivingEntity living && living != this.wither && this.wither.canAttack(living)) {
                if (living.hurtServer((ServerLevel) level, this.wither.damageSources().mobAttack(this.wither), damage)) {
                    Vec3 knockback = living.position().subtract(center);
                    if (knockback.lengthSqr() > 1.0e-4) {
                        living.knockback(0.6, -knockback.x, -knockback.z);
                    }
                    this.vex.vex$markDealtDamage();
                }
            }
        }
    }
}

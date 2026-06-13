package me.fukudck.vex.entity;

import eu.pb4.polymer.core.api.entity.PolymerEntity;
import me.fukudck.vex.mixin.accessor.WitherBossAccessor;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A wither boss that behaves exactly like the vanilla wither for normal movement and
 * skull attacks (it keeps vanilla goals and {@link WitherBoss#customServerAiStep}), but
 * periodically casts a set of custom skills. It still appears to clients as a vanilla
 * wither via {@link PolymerEntity}.
 *
 * <p>All numbers come from {@link PolymerWitherConfig}.
 */
public class PolymerWitherEntity extends WitherBoss implements PolymerEntity {

    /** Skills that pilot the wither themselves — while one runs, vanilla AI is suspended. */
    private enum Ability { NONE, SOUL_DRAIN, SLAM }

    private Ability ability = Ability.NONE;
    private int abilityTicks;
    private int skillTimer = PolymerWitherConfig.skillIntervalTicks;

    // Death sequence: the boss clings to life (stays alive/upright) and plays its death throes
    // before actually dying, so its model never falls over or vanishes mid-animation.
    private int deathSeqTicks = -1; // -1 = not dying
    private boolean finishingDeath = false;
    private float deathBarStart; // boss-bar progress when the death sequence began

    // Slanted Reckoning state
    private Vec3 slamPos = Vec3.ZERO;

    // Death Mark state (runs in parallel with normal behaviour)
    private ServerPlayer deathMarkTarget;
    private Vec3 deathMarkOrigin = Vec3.ZERO;
    private int deathMarkTimer;

    public PolymerWitherEntity(EntityType<? extends WitherBoss> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PolymerWitherConfig.maxHealth)
                .add(Attributes.MOVEMENT_SPEED, PolymerWitherConfig.movementSpeed)
                .add(Attributes.FLYING_SPEED, PolymerWitherConfig.flyingSpeed)
                .add(Attributes.FOLLOW_RANGE, PolymerWitherConfig.followRange)
                .add(Attributes.ARMOR, PolymerWitherConfig.armor);
    }

    @Override
    public EntityType<?> getPolymerEntityType(PacketContext context) {
        return EntityType.WITHER;
    }

    // ── Phase helpers ────────────────────────────────────────────────────────────

    public boolean isEnraged() {
        return getHealth() <= getMaxHealth() * PolymerWitherConfig.phase3Threshold;
    }

    /** 1, 2 or 3 based on remaining health. */
    private int phase() {
        float ratio = getHealth() / getMaxHealth();
        if (ratio <= PolymerWitherConfig.phase3Threshold) return 3;
        if (ratio <= PolymerWitherConfig.phase2Threshold) return 2;
        return 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        // Invulnerable while playing the death throes (until the finishing blow).
        if (deathSeqTicks >= 0 && !finishingDeath) {
            return false;
        }
        // No projectile immunity (the inherited "powered" arrow immunity is disabled by
        // WitherBossHurtMixin). Below 50% HP, arrows simply deal reduced damage.
        if (isPowered() && source.getDirectEntity() instanceof AbstractArrow) {
            damage *= PolymerWitherConfig.poweredArrowDamageMultiplier;
        }
        return super.hurtServer(level, source, damage);
    }

    @Override
    public void die(DamageSource source) {
        if (finishingDeath) {
            super.die(source); // the real death at the end of the sequence
            return;
        }
        if (deathSeqTicks < 0) {
            // Survive the killing blow like a totem; the death throes play out in customServerAiStep.
            deathSeqTicks = 0;
            deathBarStart = ((WitherBossAccessor) (Object) this).vex$getBossEvent().getProgress();
            enterPilotedAbility(); // freeze movement/AI in place
        }
        setHealth(1.0f);
    }

    // ── Main AI loop ─────────────────────────────────────────────────────────────

    @Override
    protected void customServerAiStep(ServerLevel level) {
        if (deathSeqTicks >= 0) {
            tickDeathSequence(level);
            return;
        }


        // Spawn invulnerability: vanilla handles it; we add the "absorb" start animation and
        // spin the boss faster and faster as the spawn completes.
        int invul = getInvulnerableTicks();
        if (invul > 0) {
            spawnAbsorbDust(level);
            super.customServerAiStep(level);
            float progress = 1.0f - invul / 220.0f; // 0 at spawn start → ~1 as it finishes
            float spin = 6.0f + progress * progress * 40.0f;
            setYRot(getYRot() + spin);
            this.yBodyRot = getYRot();
            this.yHeadRot = getYRot();
            return;
        }

        if (isEnraged()) {
            ((WitherBossAccessor) (Object) this).vex$getBossEvent().setColor(BossEvent.BossBarColor.RED);
        }

        // Death Mark counts down regardless of what else the boss is doing.
        tickDeathMark(level);

        // A piloting skill owns this tick — vanilla AI is suspended while it runs.
        if (ability == Ability.SOUL_DRAIN) {
            tickSoulDrain(level);
            return;
        }
        if (ability == Ability.SLAM) {
            tickSlam(level, getTarget());
            return;
        }

        // Otherwise: vanilla wither behaviour.
        super.customServerAiStep(level);

        if (getTarget() != null && --skillTimer <= 0) {
            startSkill(level, getTarget(), phase());
        }
    }

    // ── Skill dispatch ──────────────────────────────────────────────────────────────

    private void startSkill(ServerLevel level, LivingEntity target, int phase) {
        // Pick a skill available to the current phase.
        int roll = phase >= 2 ? this.random.nextInt(5) : this.random.nextInt(3);
        switch (roll) {
            case 0 -> castSkullRain(level, target);
            case 1 -> castWitherCage(level, target);
            case 2 -> castDeathMark(level, target);
            case 3 -> beginSoulDrain();
            default -> beginSlam(target);
        }
        skillTimer = isEnraged() ? PolymerWitherConfig.skillIntervalEnraged : PolymerWitherConfig.skillIntervalTicks;
    }

    /** Suspends vanilla movement so a piloting skill can drive the wither itself. */
    private void enterPilotedAbility() {
        setNoGravity(true);
        this.goalSelector.disableControlFlag(Goal.Flag.MOVE);
        this.goalSelector.disableControlFlag(Goal.Flag.JUMP);
        this.goalSelector.disableControlFlag(Goal.Flag.LOOK);
        this.getNavigation().stop();
        // Neutralise any in-flight move so it doesn't override our control this tick.
        this.moveControl.setWantedPosition(getX(), getY(), getZ(), 0.0);
    }

    private void exitPilotedAbility() {
        ability = Ability.NONE;
        setNoGravity(false);
        this.goalSelector.enableControlFlag(Goal.Flag.MOVE);
        this.goalSelector.enableControlFlag(Goal.Flag.JUMP);
        this.goalSelector.enableControlFlag(Goal.Flag.LOOK);
    }

    // Skull Rain — a barrage of skulls dropping randomly around the target.
    private void castSkullRain(ServerLevel level, LivingEntity target) {
        for (int i = 0; i < PolymerWitherConfig.skullRainCount; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2;
            double r = this.random.nextDouble() * PolymerWitherConfig.skullRainRadius;
            Vec3 from = new Vec3(
                    target.getX() + Math.cos(ang) * r,
                    target.getY() + PolymerWitherConfig.skullRainHeight + this.random.nextDouble() * 3.0,
                    target.getZ() + Math.sin(ang) * r);
            Vec3 dir = new Vec3((this.random.nextDouble() - 0.5) * 0.2, -1.0, (this.random.nextDouble() - 0.5) * 0.2);
            spawnSkull(level, from, dir, isEnraged());
        }
        level.levelEvent(null, 1023, blockPosition(), 0);
    }

    // Wither Cage — a ring of bow-wielding wither skeletons around the target.
    private void castWitherCage(ServerLevel level, LivingEntity target) {
        int count = PolymerWitherConfig.witherCageCount;
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2 * i) / count;
            double x = target.getX() + Math.cos(ang) * PolymerWitherConfig.witherCageRadius;
            double z = target.getZ() + Math.sin(ang) * PolymerWitherConfig.witherCageRadius;
            WitherSkeleton skeleton = EntityType.WITHER_SKELETON.create(level, EntitySpawnReason.MOB_SUMMONED);
            if (skeleton == null) {
                continue;
            }
            float yaw = (float) (Math.toDegrees(ang) + 180.0);
            skeleton.snapTo(x, target.getY(), z, yaw, 0.0f);
            skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(skeleton.blockPosition()),
                    EntitySpawnReason.MOB_SUMMONED, null);
            skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            skeleton.reassessWeaponGoal();
            skeleton.setTarget(target);
            level.addFreshEntity(skeleton);
            level.sendParticles(ParticleTypes.SOUL, x, target.getY() + 1.0, z, 12, 0.3, 0.6, 0.3, 0.02);
        }
    }

    // Death Mark — brand the target; explode on them in 5s unless they flee far enough.
    private void castDeathMark(ServerLevel level, LivingEntity target) {
        ServerPlayer player = target instanceof ServerPlayer sp ? sp : nearestPlayer(level);
        if (player == null) {
            return;
        }
        this.deathMarkTarget = player;
        this.deathMarkOrigin = player.position();
        this.deathMarkTimer = PolymerWitherConfig.deathMarkDelay;
    }

    private void tickDeathMark(ServerLevel level) {
        if (deathMarkTimer <= 0 || deathMarkTarget == null) {
            return;
        }
        if (!deathMarkTarget.isAlive()) {
            deathMarkTarget = null;
            deathMarkTimer = 0;
            return;
        }
        deathMarkTimer--;
        level.sendParticles(new DustParticleOptions(0xAA0000, 1.6f),
                deathMarkTarget.getX(), deathMarkTarget.getY() + 2.6, deathMarkTarget.getZ(),
                5, 0.3, 0.2, 0.3, 0.0);
        if (deathMarkTimer <= 0) {
            if (deathMarkTarget.position().distanceTo(deathMarkOrigin) < PolymerWitherConfig.deathMarkEscapeDistance) {
                float power = PolymerWitherConfig.deathMarkExplosionPower * (isEnraged() ? PolymerWitherConfig.enrageDamageMultiplier : 1.0f);
                level.explode(this, deathMarkTarget.getX(), deathMarkTarget.getY(), deathMarkTarget.getZ(),
                        power, false, Level.ExplosionInteraction.MOB);
            }
            deathMarkTarget = null;
        }
    }

    // Soul Drain — anchor in place and reel players in.
    private void beginSoulDrain() {
        ability = Ability.SOUL_DRAIN;
        abilityTicks = PolymerWitherConfig.soulDrainDuration;
        enterPilotedAbility();
    }

    private void tickSoulDrain(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 6, 1.2, 1.2, 1.2, 0.0);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(20.0))) {
            if (player.isSpectator() || player.isCreative()) {
                continue;
            }
            Vec3 toWither = position().add(0, 1, 0).subtract(player.position());
            if (toWither.length() < 1.5) {
                continue;
            }
            player.setDeltaMovement(player.getDeltaMovement().add(toWither.normalize().scale(PolymerWitherConfig.soulDrainStrength)));
            player.hurtMarked = true;
            level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 3, 0.2, 0.4, 0.2, 0.02);
        }
        if (--abilityTicks <= 0) {
            exitPilotedAbility();
        }
    }

    // Slanted Reckoning — wind up, then crash down diagonally for an explosion + harming pool.
    private void beginSlam(LivingEntity target) {
        ability = Ability.SLAM;
        abilityTicks = 0;
        slamPos = target != null ? target.position() : position();
        enterPilotedAbility();
    }

    private void tickSlam(ServerLevel level, LivingEntity target) {
        abilityTicks++;
        if (target != null && abilityTicks < 10) {
            slamPos = target.position(); // keep tracking during the wind-up
        }
        if (abilityTicks < 14) {
            // Wind-up: rise to a point above and offset from the target, tilting over.
            Vec3 windup = slamPos.add(-4.0, 9.0, -4.0);
            moveTowards(windup, 0.9);
            setXRot(45.0f);
            level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 2.0, getZ(), 4, 0.5, 0.5, 0.5, 0.01);
        } else {
            // Crash: dive at the locked position.
            Vec3 delta = slamPos.subtract(position());
            setDeltaMovement(delta.lengthSqr() < 1.0e-4 ? Vec3.ZERO : delta.normalize().scale(1.6));
            if (delta.length() < 2.5 || this.horizontalCollision || this.onGround() || abilityTicks > 50) {
                slamImpact(level);
                setXRot(0.0f);
                exitPilotedAbility();
            }
        }
    }

    private void slamImpact(ServerLevel level) {
        float power = PolymerWitherConfig.slamExplosionPower * (isEnraged() ? PolymerWitherConfig.enrageDamageMultiplier : 1.0f);
        level.explode(this, getX(), getY(), getZ(), power, false, Level.ExplosionInteraction.MOB);

        // Lingering "pool of harming".
        AreaEffectCloud cloud = new AreaEffectCloud(level, getX(), getY(), getZ());
        cloud.setOwner(this);
        cloud.setRadius(PolymerWitherConfig.slamCloudRadius);
        cloud.setDuration(PolymerWitherConfig.slamCloudDuration);
        cloud.setRadiusOnUse(-0.5f);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-PolymerWitherConfig.slamCloudRadius / PolymerWitherConfig.slamCloudDuration);
        cloud.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, PolymerWitherConfig.slamHarmingAmplifier));
        cloud.setCustomParticle(new DustParticleOptions(0x202020, 1.4f));
        level.addFreshEntity(cloud);
    }

    /** Drives deltaMovement toward {@code dest}, never overshooting, capped at {@code speed}. */
    private void moveTowards(Vec3 dest, double speed) {
        Vec3 delta = dest.subtract(position());
        double len = delta.length();
        if (len < 1.0e-4) {
            setDeltaMovement(Vec3.ZERO);
        } else {
            setDeltaMovement(delta.scale(Math.min(speed, len) / len));
        }
    }

    // ── Particles & death / drop flavour ───────────────────────────────────────────

    /** Start animation: dark dust drawn from the surroundings into the wither. */
    private void spawnAbsorbDust(ServerLevel level) {
        for (int i = 0; i < 6; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2;
            double r = 3.0 + this.random.nextDouble() * 3.0;
            double px = getX() + Math.cos(ang) * r;
            double py = getY() + this.random.nextDouble() * 3.0;
            double pz = getZ() + Math.sin(ang) * r;
            Vec3 vel = new Vec3(getX() - px, getY() + 1.5 - py, getZ() - pz).normalize().scale(0.2);
            // count 0 => (vel.x, vel.y, vel.z) is used as the particle's velocity.
            level.sendParticles(new DustParticleOptions(0x101010, 1.2f), px, py, pz, 0, vel.x, vel.y, vel.z, 1.0);
        }
    }

    /**
     * Death throes: the boss stays alive and upright (so its model never falls over or
     * vanishes), flashing red while it explodes and sprays skulls everywhere, then dies for
     * real with a final blast.
     */
    private void tickDeathSequence(ServerLevel level) {
        deathSeqTicks++;
        setHealth(1.0f);               // cling to life — keeps the model standing/visible
        setDeltaMovement(Vec3.ZERO);

        // Keep the boss bar in sync: vanilla isn't updating it now, so drain it to empty
        // over the death animation instead of letting it freeze at a stale value.
        float barProgress = deathBarStart * Math.max(0.0f, 1.0f - (float) deathSeqTicks / PolymerWitherConfig.deathDurationTicks);
        ((WitherBossAccessor) (Object) this).vex$getBossEvent().setProgress(barProgress);

        // The red "being killed" flash (and hurt sound), repeated through the death.
        if (deathSeqTicks % 6 == 1) {
            level.broadcastDamageEvent(this, this.damageSources().generic());
        }
        // Flashy explosions bursting all over the body.
        for (int i = 0; i < 4; i++) {
            double ex = getX() + (this.random.nextDouble() - 0.5) * 2.5;
            double ey = getY() + this.random.nextDouble() * 3.5;
            double ez = getZ() + (this.random.nextDouble() - 0.5) * 2.5;
            level.sendParticles(ParticleTypes.EXPLOSION, ex, ey, ez, 1, 0.0, 0.0, 0.0, 0.0);
        }
        if (deathSeqTicks % 4 == 0) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.5, getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        }
        // Spray skulls in every direction.
        if (deathSeqTicks % 2 == 0) {
            Vec3 head = new Vec3(getX(), getEyeY(), getZ());
            for (int i = 0; i < PolymerWitherConfig.deathSkullsPerTick; i++) {
                Vec3 dir = new Vec3(this.random.nextGaussian(), this.random.nextDouble() * 0.6, this.random.nextGaussian());
                if (dir.lengthSqr() > 1.0e-4) {
                    spawnSkull(level, head, dir, this.random.nextBoolean());
                }
            }
            if (!isSilent()) {
                level.levelEvent(null, 1024, blockPosition(), 0); // wither shoot sound
            }
        }
        if (deathSeqTicks >= PolymerWitherConfig.deathDurationTicks) {
            // Final dramatic blast, then actually die (drops the nether star + brief vanilla death).
            level.explode(this, getX(), getY() + 1.0, getZ(),
                    PolymerWitherConfig.deathExplosionPower, false, Level.ExplosionInteraction.MOB);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.0, getZ(), 6, 1.2, 1.2, 1.2, 0.0);
            finishingDeath = true;
            this.kill(level);
        }
    }

    /** Nether-star ambience when the boss's signature drop appears. */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0, getZ(), 60, 0.6, 0.8, 0.6, 0.05);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 1.0, getZ(), 40, 0.5, 0.7, 0.5, 0.15);
    }

    // ── Utilities ───────────────────────────────────────────────────────────────────

    private void spawnSkull(ServerLevel level, Vec3 from, Vec3 dir, boolean dangerous) {
        WitherSkull skull = new WitherSkull(level, this, dir.normalize());
        skull.setOwner(this);
        if (dangerous) {
            skull.setDangerous(true);
        }
        skull.setPos(from.x, from.y, from.z);
        level.addFreshEntity(skull);
    }

    private ServerPlayer nearestPlayer(ServerLevel level) {
        ServerPlayer best = null;
        double bestSqr = Double.MAX_VALUE;
        double range = getAttributeValue(Attributes.FOLLOW_RANGE) + 8.0;
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(range))) {
            if (player.isSpectator() || !player.isAlive()) {
                continue;
            }
            double d = distanceToSqr(player);
            if (d < bestSqr) {
                bestSqr = d;
                best = player;
            }
        }
        return best;
    }
}

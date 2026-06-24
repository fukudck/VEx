package me.fukudck.vex.entity.wither;

import eu.pb4.polymer.core.api.entity.PolymerEntity;
import me.fukudck.vex.entity.wither.goals.WitherChargeAttackGoal;
import me.fukudck.vex.entity.wither.goals.WitherSlamAttackGoal;
import me.fukudck.vex.entity.wither.goals.WitherStrafeShootGoal;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * A server-side clone of the vanilla wither. It reuses all of {@link WitherBoss}'s
 * behaviour, but is registered under its own {@code vex:polymer_wither} entity type
 * so the mod owns it. {@link PolymerEntity} makes it appear to vanilla clients as a
 * regular wither, since the synched data layout is inherited unchanged from
 * {@link WitherBoss}.
 *
 * Wither combat rework adapted from Mob AI Tweaks by n0t_UN_Owen/NotUnaNancyOwen
 * (MIT/CC0-1.0), scoped to this Polymer entity.
 */
public class PolymerWitherEntity extends WitherBoss implements PolymerEntity {

    private static final int EXTENDED_DEATH_TICKS = 200;

    private final int[] headAttacksCounter = new int[] {0, 0, 0, 0};
    private int slamTime;
    private int chargeTime;
    private boolean blue;
    private boolean enraged;
    private DamageSource lastDamageSource;

    public PolymerWitherEntity(EntityType<? extends WitherBoss> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return WitherBoss.createAttributes()
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 120.0D);
    }

    @Override
    public EntityType<?> getPolymerEntityType(PacketContext context) {
        return EntityType.WITHER;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new WitherChargeAttackGoal(this));
        this.goalSelector.addGoal(0, new WitherSlamAttackGoal(this));
        this.goalSelector.addGoal(1, new WitherStrafeShootGoal(this));
        this.goalSelector.removeAllGoals(RangedAttackGoal.class::isInstance);
    }


    @Override
    protected void customServerAiStep(ServerLevel level) {
        float healthBeforeTick = getHealth();
        boolean suppressPassiveHeal = getInvulnerableTicks() <= 0 && getTarget() != null && !isEnraged();
        super.customServerAiStep(level);

        if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.NOTCHED_6) bossEvent.setOverlay(BossEvent.BossBarOverlay.NOTCHED_6);
        if (suppressPassiveHeal && tickCount % 20 == 0 && getHealth() > healthBeforeTick) {
            setHealth(Math.max(healthBeforeTick, getHealth() - 1.0F));
        }
        if (isEnraged()) {
            if (getHealth() >= getMaxHealth()) {
                bossEvent.setName(bossEvent.getName().copy().withStyle(ChatFormatting.WHITE));
                setEnraged(false);
            }
            else bossEvent.setName(bossEvent.getName().copy().withStyle(ChatFormatting.RED));
            if (!level().isClientSide()) {
                for (int i = 0; i < nextHeadUpdate.length; i++) {
                    if (nextHeadUpdate[i] > tickCount) nextHeadUpdate[i] -= 4;
                    else if (nextHeadUpdate[i] < tickCount) nextHeadUpdate[i] = tickCount;
                }
            }
        }
        else if ((getChargeTime() > 0 || getSlamTime() > 0) && !level().isClientSide()) {
            for (int i = 0; i < nextHeadUpdate.length; i++) nextHeadUpdate[i] = tickCount + getRandom().nextIntBetweenInclusive(5, 15);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.isNoAi()) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        }
    }

    @Override
    public boolean isPowered() {
        return this.getHealth() <= this.getMaxHealth() * 0.5F;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("VExChargeAttackTime", getChargeTime());
        output.putInt("VExSlamAttackTime", getSlamTime());
        output.putBoolean("VExIsEnraged", isEnraged());
        output.putBoolean("VExIsBlue", blue);
        output.putInt("VExDestroyBlocksTick", destroyBlocksTick);
        output.putIntArray("VExNextHeadUpdate", Arrays.copyOf(nextHeadUpdate, nextHeadUpdate.length));
        output.putIntArray("VExUntilChargedSkull", Arrays.copyOf(headAttacksCounter, headAttacksCounter.length));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setChargeTime(input.getIntOr("VExChargeAttackTime", 0));
        setSlamTime(input.getIntOr("VExSlamAttackTime", 0));
        setEnraged(input.getBooleanOr("VExIsEnraged", false));
        setBlue(input.getBooleanOr("VExIsBlue", false));
        destroyBlocksTick = input.getIntOr("VExDestroyBlocksTick", destroyBlocksTick);
        input.getIntArray("VExNextHeadUpdate").ifPresent(values -> System.arraycopy(values, 0, nextHeadUpdate, 0, Math.min(values.length, nextHeadUpdate.length)));
        input.getIntArray("VExUntilChargedSkull").ifPresent(values -> System.arraycopy(values, 0, headAttacksCounter, 0, Math.min(values.length, headAttacksCounter.length)));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        lastDamageSource = source;
        if (destroyBlocksTick >= 20) destroyBlocksTick = 0;
        if (shouldIgnoreDamage(level, source)) return false;
        if (source.is(DamageTypes.WIND_CHARGE)) amount += (float) getAttributeValue(Attributes.ARMOR) / 3.0F;
        else if (source.is(DamageTypes.MAGIC)) amount += (float) (int) (amount * 1.15F);
        else if (source.is(DamageTypes.ARROW) && beBlue()) amount *= 0.5F;
        else if (shouldEnrageFrom(source, amount)) {
            setEnraged(true);
            heal(amount * 2.0F);
            if (level.getServer() != null) {
                level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("entity.vex.polymer_wither.enraged").withStyle(ChatFormatting.RED), false);
            }
            bossEvent.setName(bossEvent.getName().copy().withStyle(ChatFormatting.RED));
            return super.hurtServer(level, source, getMaxHealth() * 0.2F);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        lastDamageSource = damageSource;
        bossEvent.setVisible(false);
        bossEvent.removeAllPlayers();
        setTarget(null);
        for (int i = 0; i < 3; i++) setAlternativeTarget(i, 0);
        super.die(damageSource);
    }

    @Override
    protected void tickDeath() {
        if (lastDamageSource == null || lastDamageSource.is(DamageTypes.GENERIC_KILL)) {
            super.tickDeath();
            return;
        }
        getNavigation().stop();
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(-movement.x(), 0.1D, -movement.z());
        goalSelector.getAvailableGoals().forEach(goal -> goal.stop());
        targetSelector.getAvailableGoals().forEach(goal -> goal.stop());
        if (level().isClientSide()) {
            hurtTime = getRandom().nextIntBetweenInclusive(1, 9);
            level().addParticle(ParticleTypes.EXPLOSION, getX() + getRandom().nextIntBetweenInclusive(-3, 3), (getEyeY() + getY()) * 0.5D + getRandom().nextIntBetweenInclusive(-3, 3), getZ() + getRandom().nextIntBetweenInclusive(-3, 3), 0.0D, 0.0D, 0.0D);
            level().addParticle(ParticleTypes.EXPLOSION, getX() + getRandom().nextIntBetweenInclusive(-3, 3), (getEyeY() + getY()) * 0.5D + getRandom().nextIntBetweenInclusive(-3, 3), getZ() + getRandom().nextIntBetweenInclusive(-3, 3), 0.0D, 0.0D, 0.0D);
            return;
        }
        if (!(level() instanceof ServerLevel serverLevel)) return;
        if (++deathTime % 10 == 0) {
            if (shouldDropExperience() && lastDamageSource.getEntity() != null) dropExperience(serverLevel, lastDamageSource.getEntity());
            performRangedAttack(getRandom().nextInt(4), getX() + getRandom().nextIntBetweenInclusive(-100, 100), getY() + getRandom().nextIntBetweenInclusive(-100, 100), getZ() + getRandom().nextIntBetweenInclusive(-100, 100), getRandom().nextBoolean());
        }
        if (deathTime == EXTENDED_DEATH_TICKS - 1) {
            level().explode(this, damageSources().explosion(this, this), new ExplosionDamageCalculator(), position(), 8.0F, false, Level.ExplosionInteraction.MOB);
            if (!isSilent()) playSound(SoundEvents.WITHER_DEATH, getSoundVolume() * 1.3F, getVoicePitch());
        }
        else if (!isRemoved() && deathTime >= EXTENDED_DEATH_TICKS) {
            super.dropAllDeathLoot(serverLevel, lastDamageSource);
            gameEvent(GameEvent.ENTITY_DIE);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource damageSource) {
        if (lastDamageSource != null && deathTime < EXTENDED_DEATH_TICKS) return;
        super.dropAllDeathLoot(level, damageSource);
    }

    @Override
    protected void setRot(float yaw, float pitch) {
        super.setRot(yBodyRot, pitch);
    }

    public boolean handleRangedAttackHead(int headIndex, LivingEntity target) {
        if (getInvulnerableTicks() > 0 || getChargeTime() > 0 || getSlamTime() > 0) {
            setBlue(false);
            return true;
        }
        double targetX = target.getX();
        double targetY = target.getY() + target.getEyeHeight() * 0.5D;
        double targetZ = target.getZ();
        float healthRatio = getHealth() / getMaxHealth();
        if (headIndex == 0) {
            performRangedAttack(headIndex, targetX, targetY, targetZ, true);
            return true;
        }
        if (healthRatio < 0.6666F || headAttacksCounter[headIndex] < 0) {
            if (headAttacksCounter[headIndex] <= 0 || healthRatio < 0.1666F) {
                headAttacksCounter[headIndex] = healthRatio <= 0.3333F ? 4 : 8;
                performRangedAttack(headIndex, targetX, targetY, targetZ, true);
                return true;
            }
            headAttacksCounter[headIndex]--;
        }
        return false;
    }

    public boolean shouldCancelRangedAttack() {
        if (getInvulnerableTicks() > 0 || getChargeTime() > 0 || getSlamTime() > 0) {
            setBlue(false);
            return true;
        }
        return false;
    }

    public boolean beBlue() {
        return getHealth() <= getMaxHealth() * 0.1666F || blue;
    }

    private boolean shouldIgnoreDamage(ServerLevel level, DamageSource source) {
        return isInvulnerableTo(level, source)
                || (getInvulnerableTicks() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
                || source.is(DamageTypes.BAD_RESPAWN_POINT)
                || source.is(DamageTypes.IN_FIRE)
                || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.CAMPFIRE)
                || source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.WITHER)
                || source.is(DamageTypeTags.WITHER_IMMUNE_TO)
                || source.getEntity() == this
                || source.getDirectEntity() == this
                || source.getEntity() instanceof WitherBoss;
    }

    private boolean shouldEnrageFrom(DamageSource source, float amount) {
        return !isEnraged()
                && amount >= getMaxHealth() * 0.2F
                && !isDamageType(source, DamageTypes.FELL_OUT_OF_WORLD)
                && !isDamageType(source, DamageTypes.OUTSIDE_BORDER)
                && !isDamageType(source, DamageTypes.GENERIC_KILL)
                && !isDamageType(source, DamageTypes.CRAMMING);
    }

    private boolean isDamageType(DamageSource source, ResourceKey<DamageType> key) {
        return source.is(key);
    }

    public int getSlamTime() {
        return slamTime;
    }

    public void setSlamTime(int slamTime) {
        if (slamTime >= 20 && getTarget() != null && !hasLineOfSight(getTarget())) destroyBlocksTick = 0;
        this.slamTime = slamTime;
    }

    public int getChargeTime() {
        return chargeTime;
    }

    public void setChargeTime(int chargeTime) {
        if (chargeTime >= 20 && getTarget() != null) destroyBlocksTick = 0;
        this.chargeTime = chargeTime;
    }

    public boolean isBlue() {
        return blue;
    }

    public void setBlue(boolean blue) {
        this.blue = blue;
    }

    public boolean isEnraged() {
        return enraged;
    }

    public void setEnraged(boolean enraged) {
        this.enraged = enraged;
    }
}

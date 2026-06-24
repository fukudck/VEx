package me.fukudck.vex.entity.wither;

import eu.pb4.polymer.core.api.entity.PolymerEntity;
import me.fukudck.vex.entity.wither.goals.WitherChargeAttackGoal;
import me.fukudck.vex.entity.wither.goals.WitherSlamAttackGoal;
import me.fukudck.vex.entity.wither.goals.WitherStrafeShootGoal;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.Level;

/**
 * A server-side clone of the vanilla wither. It reuses all of {@link WitherBoss}'s
 * behaviour, but is registered under its own {@code vex:polymer_wither} entity type
 * so the mod owns it. {@link PolymerEntity} makes it appear to vanilla clients as a
 * regular wither, since the synched data layout is inherited unchanged from
 * {@link WitherBoss}.
 */
public class PolymerWitherEntity extends WitherBoss implements PolymerEntity {

    private static final EntityDataAccessor<Integer> SLAM_TIME = SynchedEntityData.defineId(PolymerWitherEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHARGE_TIME = SynchedEntityData.defineId(PolymerWitherEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BLUE = SynchedEntityData.defineId(PolymerWitherEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ENRAGED = SynchedEntityData.defineId(PolymerWitherEntity.class, EntityDataSerializers.BOOLEAN);
    private int[] skullCooldowns;

    public PolymerWitherEntity(EntityType<? extends WitherBoss> type, Level level) {
        super(type, level);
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
        this.goalSelector.removeGoal(this.goalSelector.getAvailableGoals().stream().filter(goal -> goal.getGoal().getClass().getPackageName().startsWith("net.minecraft")).findFirst().get().getGoal());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(SLAM_TIME, 0);
        entityData.define(CHARGE_TIME, 0);
        entityData.define(BLUE, false);
        entityData.define(ENRAGED, false);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);

        if(bossEvent.getOverlay() != BossEvent.BossBarOverlay.NOTCHED_6) bossEvent.setOverlay(BossEvent.BossBarOverlay.NOTCHED_6);
        if(isEnraged()) {
            if(getHealth() >= getMaxHealth()) {
                bossEvent.setName(bossEvent.getName().copy().withStyle(ChatFormatting.WHITE));
                getEntityData().set(ENRAGED, false);
            }
            else bossEvent.setName(bossEvent.getName().copy().withStyle(ChatFormatting.RED));
            if(!level().isClientSide()) for(int i = 0; i < skullCooldowns.length; i++) if(skullCooldowns[i] > 0) skullCooldowns[i] -= 4;
            else if(skullCooldowns[i] < 0) skullCooldowns[i] = 0;
        }
        else if((getChargeTime() > 0 || getSlamTime() > 0) && !level().isClientSide()) for(int i = 0; i < skullCooldowns.length; i++) skullCooldowns[i] = getRandom().nextIntBetweenInclusive(5, 15);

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

    public int getSlamTime() {
        return entityData.get(SLAM_TIME);
    }

    public void setSlamTime(int slamTime) {
        entityData.set(SLAM_TIME, slamTime);
    }

    public int getChargeTime() {
        return entityData.get(CHARGE_TIME);
    }

    public void setChargeTime(int chargeTime) {
        entityData.set(CHARGE_TIME, chargeTime);
    }

    public boolean isBlue() {
        return entityData.get(BLUE);
    }

    public void setBlue(boolean blue) {
        entityData.set(BLUE, blue);
    }
    public boolean isEnraged() {
        return entityData.get(ENRAGED);
    }

    public void setEnraged(boolean enraged) {
        entityData.set(ENRAGED, enraged);
    }
}

package me.fukudck.vex.entity.deformation;

import eu.pb4.polymer.core.api.entity.PolymerEntity;
import me.fukudck.vex.registries.VExEntities;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class DeformationMobEntity extends Monster implements PolymerEntity {
    public DeformationMobEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 4.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public EntityType<?> getPolymerEntityType(PacketContext context) {
        EntityType<?> type = this.getType();
        if (type == VExEntities.WATCHLING) return EntityType.WARDEN;
        if (type == VExEntities.SNARELING) return EntityType.IRON_GOLEM;
        if (type == VExEntities.MAWLING) return EntityType.RAVAGER;
        if (type == VExEntities.DELUSIONER) return EntityType.ILLUSIONER;
        if (type == VExEntities.LOCAL_ENDERMAN) return EntityType.ENDERMAN;
        if (type == VExEntities.WHITE_SKELETON) return EntityType.SKELETON;
        if (type == VExEntities.BLACK_SKELETON) return EntityType.WITHER_SKELETON;
        if (type == VExEntities.DEFORMATTED_PILLAGER) return EntityType.PILLAGER;
        if (type == VExEntities.NATURALIZED_SPIDER) return EntityType.SPIDER;
        if (type == VExEntities.MISS_GEBURT) return EntityType.HUSK;
        if (type == VExEntities.MINI_MISS_GEBURT) return EntityType.SILVERFISH;
        return EntityType.BREEZE;
    }

}
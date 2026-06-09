package me.fukudck.vex.mixin;

import me.fukudck.vex.entity.PolymerWitherConfig;
import me.fukudck.vex.entity.PolymerWitherEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Scales wither-skull impact damage when the skull was fired by an enraged
 * {@link PolymerWitherEntity} (phase 3), implementing the "damage massively increased"
 * part of the enrage phase.
 */
@Mixin(WitherSkull.class)
public class WitherSkullMixin {

    @ModifyConstant(method = "onHitEntity", constant = @Constant(floatValue = 8.0f))
    private float vex$enrageDamage(float original) {
        Entity owner = ((WitherSkull) (Object) this).getOwner();
        if (owner instanceof PolymerWitherEntity wither && wither.isEnraged()) {
            return original * PolymerWitherConfig.enrageDamageMultiplier;
        }
        return original;
    }
}

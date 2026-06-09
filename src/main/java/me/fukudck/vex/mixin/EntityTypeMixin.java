package me.fukudck.vex.mixin;

import me.fukudck.vex.registries.VExEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces every vanilla wither with the mod's {@link VExEntities#POLYMER_WITHER}.
 * {@code create(Level, EntitySpawnReason)} is the single chokepoint all spawn routes
 * funnel through — the wither summon structure, {@code /summon}, spawn eggs, and
 * chunk-loading of saved withers — so intercepting it here covers them all. The
 * substitute itself has a different type, so it passes straight through without
 * recursing.
 */
@Mixin(EntityType.class)
public class EntityTypeMixin {

    @Inject(
            method = "create(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/EntitySpawnReason;)Lnet/minecraft/world/entity/Entity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void vex$replaceWither(Level level, EntitySpawnReason reason, CallbackInfoReturnable<Entity> cir) {
        if ((Object) this == EntityType.WITHER) {
            cir.setReturnValue(VExEntities.POLYMER_WITHER.create(level, reason));
        }
    }
}

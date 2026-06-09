package me.fukudck.vex.mixin;

import me.fukudck.vex.entity.PolymerWitherEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla withers are immune to arrows and wind charges while "powered" (below half HP).
 * The custom boss removes that immunity entirely — instead it just takes reduced arrow
 * damage (handled in {@link PolymerWitherEntity#hurtServer}). This redirects the
 * {@code isPowered()} check guarding the immunity branch so it never triggers for our boss.
 */
@Mixin(WitherBoss.class)
public class WitherBossHurtMixin {

    @Redirect(
            method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;isPowered()Z")
    )
    private boolean vex$removeProjectileImmunity(WitherBoss self) {
        if (self instanceof PolymerWitherEntity) {
            return false; // skip the powered projectile-immunity branch
        }
        return self.isPowered();
    }
}

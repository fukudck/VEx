package me.fukudck.vex.mixin.accessor;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the wither's private boss bar so {@code PolymerWitherEntity} can drive its
 * progress and colour from its own custom AI loop.
 */
@Mixin(WitherBoss.class)
public interface WitherBossAccessor {
    @Accessor("bossEvent")
    ServerBossEvent vex$getBossEvent();
}

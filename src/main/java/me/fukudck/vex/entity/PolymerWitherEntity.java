package me.fukudck.vex.entity;

import eu.pb4.polymer.core.api.entity.PolymerEntity;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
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

    public PolymerWitherEntity(EntityType<? extends WitherBoss> type, Level level) {
        super(type, level);
    }

    @Override
    public EntityType<?> getPolymerEntityType(PacketContext context) {
        return EntityType.WITHER;
    }
}

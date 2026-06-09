package me.fukudck.vex.registries;

import eu.pb4.polymer.core.api.entity.PolymerEntityUtils;
import me.fukudck.vex.VEx;
import me.fukudck.vex.entity.PolymerWitherEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.Blocks;

public class VExEntities {

    public static final EntityType<PolymerWitherEntity> POLYMER_WITHER = register(
            "polymer_wither",
            EntityType.Builder.of(PolymerWitherEntity::new, MobCategory.MONSTER)
                    .fireImmune()
                    .immuneTo(Blocks.WITHER_ROSE)
                    .sized(0.9f, 3.5f)
                    .clientTrackingRange(10)
                    .notInPeaceful()
    );

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(
            String name,
            EntityType.Builder<T> builder
    ) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(
                Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(VEx.MOD_ID, name)
        );
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
        PolymerEntityUtils.registerType(type);
        return type;
    }

    public static void init() {
        VEx.LOGGER.info("Registering VEx entities");
        FabricDefaultAttributeRegistry.register(POLYMER_WITHER, WitherBoss.createAttributes().build());
    }
}

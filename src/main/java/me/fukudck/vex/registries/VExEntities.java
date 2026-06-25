package me.fukudck.vex.registries;

import eu.pb4.polymer.core.api.entity.PolymerEntityUtils;
import me.fukudck.vex.VEx;
import me.fukudck.vex.entity.PolymerWitherEntity;
import me.fukudck.vex.entity.deformation.DeformationMobEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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


    public static final EntityType<DeformationMobEntity> BLASTLING = registerDeformationMob("blastling", 0.9f, 1.9f);
    public static final EntityType<DeformationMobEntity> WATCHLING = registerDeformationMob("watchling", 0.9f, 2.9f);
    public static final EntityType<DeformationMobEntity> SNARELING = registerDeformationMob("snareling", 1.4f, 2.7f);
    public static final EntityType<DeformationMobEntity> MAWLING = registerDeformationMob("mawling", 1.95f, 2.2f);
    public static final EntityType<DeformationMobEntity> DELUSIONER = registerDeformationMob("delusioner", 0.6f, 1.95f);
    public static final EntityType<DeformationMobEntity> LOCAL_ENDERMAN = registerDeformationMob("local_enderman", 0.6f, 2.9f);
    public static final EntityType<DeformationMobEntity> WHITE_SKELETON = registerDeformationMob("white_skeleton", 0.6f, 1.99f);
    public static final EntityType<DeformationMobEntity> BLACK_SKELETON = registerDeformationMob("black_skeleton", 0.7f, 2.4f);
    public static final EntityType<DeformationMobEntity> DEFORMATTED_PILLAGER = registerDeformationMob("deformatted_pillager", 0.6f, 1.95f);
    public static final EntityType<DeformationMobEntity> NATURALIZED_SPIDER = registerDeformationMob("naturalized_spider", 1.4f, 0.9f);
    public static final EntityType<DeformationMobEntity> MISS_GEBURT = registerDeformationMob("missgeburt", 0.9f, 1.95f);
    public static final EntityType<DeformationMobEntity> MINI_MISS_GEBURT = registerDeformationMob("mini_missgeburt", 0.45f, 0.55f);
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


    private static EntityType<DeformationMobEntity> registerDeformationMob(String name, float width, float height) {
        return register(
                name,
                EntityType.Builder.of(DeformationMobEntity::new, MobCategory.MONSTER)
                        .sized(width, height)
                        .clientTrackingRange(8)
                        .notInPeaceful()
        );
    }
    public static void init() {
        VEx.LOGGER.info("Registering VEx entities");
        FabricDefaultAttributeRegistry.register(POLYMER_WITHER, PolymerWitherEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(BLASTLING, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(WATCHLING, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(SNARELING, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(MAWLING, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(DELUSIONER, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(LOCAL_ENDERMAN, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(WHITE_SKELETON, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(BLACK_SKELETON, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(DEFORMATTED_PILLAGER, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(NATURALIZED_SPIDER, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(MISS_GEBURT, DeformationMobEntity.createAttributes().build());
        FabricDefaultAttributeRegistry.register(MINI_MISS_GEBURT, DeformationMobEntity.createAttributes().build());
    }
}

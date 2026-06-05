package me.fukudck.vex.registries;

import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import me.fukudck.vex.VEx;
import me.fukudck.vex.entity.block.WaystoneBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class VExBlockEntities {

    public static final BlockEntityType<WaystoneBlockEntity> WAYSTONE_BLOCK_ENTITY = register(
            "waystone_block_entity",
            WaystoneBlockEntity::new,
            VExBlocks.ANDESITE_WAYSTONE,
            VExBlocks.COPPER_WAYSTONE,
            VExBlocks.DEEPSLATE_WAYSTONE,
            VExBlocks.MOSSY_WAYSTONE,
            VExBlocks.NETHER_WAYSTONE,
            VExBlocks.PRISMARINE_WAYSTONE,
            VExBlocks.QUARTZ_WAYSTONE,
            VExBlocks.RED_SAND_WAYSTONE,
            VExBlocks.SAND_WAYSTONE,
            VExBlocks.TUFF_WAYSTONE
    );

    private static <T extends WaystoneBlockEntity> BlockEntityType<T> register(
            String name,
            FabricBlockEntityTypeBuilder.Factory<T> factory,
            Block... blocks
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);
        var x =  Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                id,
                FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build()
        );
        PolymerBlockUtils.registerBlockEntity(x);
        return x;
    }

    public static void init() {
        VEx.LOGGER.info("Registering VEx block entities");
    }
}
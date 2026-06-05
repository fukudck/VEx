package me.fukudck.vex.registries;

import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import me.fukudck.vex.VEx;
import me.fukudck.vex.entity.block.WaystoneBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;


public class VExBlockEntities {


    public static final BlockEntityType<WaystoneBlockEntity> WAYSTONE_BLOCK_ENTITY = register("waystone_block_entity",
            FabricBlockEntityTypeBuilder.create(WaystoneBlockEntity::new, VExBlocks.ANDESITE_WAYSTONE));

    public static <T extends BlockEntity> BlockEntityType<T> register(String path, FabricBlockEntityTypeBuilder<T> item) {
        var x = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(VEx.MOD_ID, path), item.build());
        PolymerBlockUtils.registerBlockEntity(x);
        return x;
    }

    public static void init() {
        VEx.LOGGER.info("Registering VEx block entities");
    }
}
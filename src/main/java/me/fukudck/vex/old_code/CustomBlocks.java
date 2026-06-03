package me.fukudck.vex.old_code;

import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockModel;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.core.api.item.PolymerBlockItem;
import me.fukudck.vex.VEx;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;



public class CustomBlocks extends Block implements PolymerTexturedBlock {
    private final BlockState polymerBlockState;

    public static final CustomBlocks CONDENSED_DIRT  = register(
                "condensed_dirt",
                BlockModelType.FULL_BLOCK,
                BlockBehaviour.Properties.of().sound(SoundType.GRASS).requiresCorrectToolForDrops(),
                true
    );


    public CustomBlocks(Properties settings, BlockModelType type, String modelID) {
        super(settings);
        this.polymerBlockState = PolymerBlockResourceUtils.requestBlock(type, PolymerBlockModel.of(Identifier.fromNamespaceAndPath(VEx.MOD_ID, "block/" + modelID)));
    }

    private static CustomBlocks register(String name, BlockModelType type, Properties settings, boolean shouldRegisterItem) {
        // Create a registry key for the block
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);
        // Create the block instance
        CustomBlocks block = new CustomBlocks(settings.setId(ResourceKey.create(Registries.BLOCK, id)), type, name);

        // Sometimes, you may not want to register an item for the block.
        // Eg: if it's a technical block like `minecraft:moving_piston` or `minecraft:end_gateway`
        if (shouldRegisterItem) {
            // Items need to be registered with a different type of registry key, but the ID
            // can be the same.

            PolymerBlockItem blockItem = new PolymerBlockItem(
                    block,
                    new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()
            );

            Registry.register(BuiltInRegistries.ITEM, id, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }



    public static void registerBlocks() {
        VEx.LOGGER.info("Registering ModBlocks");

    }



    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        return this.polymerBlockState;
    }
}
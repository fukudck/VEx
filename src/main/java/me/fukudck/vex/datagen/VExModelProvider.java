package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public class VExModelProvider extends FabricModelProvider {
    public VExModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        blockModelGenerators.createTrivialCube(VExBlocks.EXPLOSIVE_DIRT);
        blockModelGenerators.createTrivialCube(VExBlocks.HEALING_CRYSTAL);
        blockModelGenerators.createAxisAlignedPillarBlock(VExBlocks.CONDENSED_OAK_LOG, TexturedModel.COLUMN_ALT);
        blockModelGenerators.createTrivialCube(VExBlocks.FLUORITE_BLOCK);
        blockModelGenerators.createTrivialCube(VExBlocks.RAW_FLUORITE_BLOCK);


        createWaystoneBlockstate(blockModelGenerators, VExBlocks.ANDESITE_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.COPPER_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.DEEPSLATE_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.MOSSY_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.NETHER_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.PRISMARINE_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.QUARTZ_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.RED_SAND_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.SAND_WAYSTONE);
        createWaystoneBlockstate(blockModelGenerators, VExBlocks.TUFF_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.ANDESITE_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.COPPER_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.DEEPSLATE_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.MOSSY_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.NETHER_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.PRISMARINE_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.QUARTZ_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.RED_SAND_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.SAND_WAYSTONE);
//        blockModelGenerators.createTrivialCube(VExBlocks.TUFF_WAYSTONE);



    }

    private void createWaystoneBlockstate(BlockModelGenerators gen, Block block) {
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
        Identifier modelId = Identifier.fromNamespaceAndPath(blockId.getNamespace(), "block/" + blockId.getPath());
        Identifier itemModelId = Identifier.fromNamespaceAndPath(blockId.getNamespace(), "item/" + blockId.getPath());

        // Generates blockstates/<name>.json
        gen.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(modelId))
        );

        // Generates items/<name>.json
        gen.registerSimpleItemModel(block, itemModelId);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(VExItems.FLUORITE, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(VExItems.RAW_FLUORITE, ModelTemplates.FLAT_ITEM);
    }
}
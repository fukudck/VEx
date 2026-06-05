package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;

public class VExModelProvider extends FabricModelProvider {
    public VExModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        blockModelGenerators.createTrivialCube(VExBlocks.EXPLOSIVE_DIRT);
        blockModelGenerators.createTrivialCube(VExBlocks.HEALING_CRYSTAL);
        blockModelGenerators.createAxisAlignedPillarBlock(VExBlocks.CONDENSED_OAK_LOG, TexturedModel.COLUMN_ALT);
        blockModelGenerators.createTrivialCube(VExBlocks.ANDESITE_WAYSTONE);
        blockModelGenerators.createTrivialCube(VExBlocks.FLUORITE_BLOCK);
        blockModelGenerators.createTrivialCube(VExBlocks.RAW_FLUORITE_BLOCK);

    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(VExItems.FLUORITE, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(VExItems.RAW_FLUORITE, ModelTemplates.FLAT_ITEM);
    }
}
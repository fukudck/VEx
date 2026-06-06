package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(VExBlocks.FLUORITE_BLOCK)
                .add(VExBlocks.RAW_FLUORITE_BLOCK)
                .add(VExBlocks.HEALING_CRYSTAL)
                .add(VExBlocks.ANDESITE_WAYSTONE)
                .add(VExBlocks.COPPER_WAYSTONE)
                .add(VExBlocks.DEEPSLATE_WAYSTONE)
                .add(VExBlocks.MOSSY_WAYSTONE)
                .add(VExBlocks.NETHER_WAYSTONE)
                .add(VExBlocks.PRISMARINE_WAYSTONE)
                .add(VExBlocks.RED_SAND_WAYSTONE)
                .add(VExBlocks.SAND_WAYSTONE)
                .add(VExBlocks.TUFF_WAYSTONE);

        valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE)
                .add(VExBlocks.CONDENSED_OAK_LOG);

        valueLookupBuilder(BlockTags.NEEDS_IRON_TOOL)
                .add(VExBlocks.FLUORITE_BLOCK)
                .add(VExBlocks.RAW_FLUORITE_BLOCK)
                .add(VExBlocks.HEALING_CRYSTAL)
                .add(VExBlocks.CONDENSED_OAK_LOG);
    }
}
package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {
    public ModBlockLootTableProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(packOutput, registriesFuture);
    }

    @Override
    public void generate() {
        dropSelf(VExBlocks.HEALING_CRYSTAL);
        dropSelf(VExBlocks.CONDENSED_OAK_LOG);
        dropSelf(VExBlocks.FLUORITE_BLOCK);
        dropSelf(VExBlocks.RAW_FLUORITE_BLOCK);
        dropSelf(VExBlocks.ANDESITE_WAYSTONE);
        dropSelf(VExBlocks.COPPER_WAYSTONE);
        dropSelf(VExBlocks.DEEPSLATE_WAYSTONE);
        dropSelf(VExBlocks.MOSSY_WAYSTONE);
        dropSelf(VExBlocks.NETHER_WAYSTONE);
        dropSelf(VExBlocks.PRISMARINE_WAYSTONE);
        dropSelf(VExBlocks.RED_SAND_WAYSTONE);
        dropSelf(VExBlocks.SAND_WAYSTONE);
        dropSelf(VExBlocks.TUFF_WAYSTONE);


    }
}
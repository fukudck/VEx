package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class VExLootTableProvider extends FabricBlockLootSubProvider {
    public VExLootTableProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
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



//        add(Blocks.CREAKING_HEART, LootTable.lootTable().withPool(applyExplosionCondition(VExItems.AMBER_EYE, LootPool.lootPool()
//                .setRolls(ConstantValue.exactly(1))
//                .when(TimeCheck.time(registries.lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(ResourceKey.create(Registries.WORLD_CLOCK, Identifier.withDefaultNamespace("overworld"))), IntRange.range(13000, 23000)).setPeriod(24000))
//                .when(LootItemRandomChanceCondition.randomChance(0.30f))
//                .add(LootItem.lootTableItem(VExItems.AMBER_EYE))))
//        );

//        add(Blocks.SUSPICIOUS_SAND, LootTable.lootTable().withPool(applyExplosionCondition(VExItems.ARCHAIC_EYE, LootPool.lootPool()
//                .setRolls(ConstantValue.exactly(1))
//                .when(LootItemRandomChanceCondition.randomChance(0.5f))
//                .add(LootItem.lootTableItem(VExItems.ARCHAIC_EYE))))
//        );
//
//        add(Blocks.SUSPICIOUS_GRAVEL, LootTable.lootTable().withPool(applyExplosionCondition(VExItems.ARCHAIC_EYE, LootPool.lootPool()
//                .setRolls(ConstantValue.exactly(1))
//                .when(LootItemRandomChanceCondition.randomChance(0.5f))
//                .add(LootItem.lootTableItem(VExItems.ARCHAIC_EYE))))
//        );






    }
}
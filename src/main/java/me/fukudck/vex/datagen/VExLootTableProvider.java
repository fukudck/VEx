package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.TimeCheck;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.concurrent.CompletableFuture;

public class VExLootTableProvider extends FabricBlockLootSubProvider {
    public VExLootTableProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(packOutput, registriesFuture);
    }

    private static final int NIGHT_START = 13000;
    private static final int NIGHT_END = 23000;

    @Override
    public void generate() {
        dropSelf(VExBlocks.HEALING_CRYSTAL);
        dropSelf(VExBlocks.CONDENSED_OAK_LOG);
        dropSelf(VExBlocks.FLUORITE_BLOCK);
        dropSelf(VExBlocks.RAW_FLUORITE_BLOCK);
        dropSelf(VExBlocks.ANDESITE_WAYSTONE);


        add(Blocks.CREAKING_HEART, LootTable.lootTable().withPool(applyExplosionCondition(VExItems.AMBER_EYE, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(TimeCheck.time(registries.lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(ResourceKey.create(Registries.WORLD_CLOCK, Identifier.withDefaultNamespace("overworld"))), IntRange.range(13000, 23000)).setPeriod(24000))
                .when(LootItemRandomChanceCondition.randomChance(0.30f))
                .add(LootItem.lootTableItem(VExItems.AMBER_EYE))))
        );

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
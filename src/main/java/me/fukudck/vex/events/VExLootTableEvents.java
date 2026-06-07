package me.fukudck.vex.events;

import me.fukudck.vex.VEx;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;


import java.util.List;

public class VExLootTableEvents {
    
    private static final List<Identifier> ARCHAEOLOGY_TABLES = List.of(
            Identifier.withDefaultNamespace("archaeology/desert_well"),
            Identifier.withDefaultNamespace("archaeology/desert_pyramid"),
            Identifier.withDefaultNamespace("archaeology/ocean_ruin_cold"),
            Identifier.withDefaultNamespace("archaeology/ocean_ruin_warm"),
            Identifier.withDefaultNamespace("archaeology/trail_ruins_common"),
            Identifier.withDefaultNamespace("archaeology/trail_ruins_rare")
    );
    
    public static void register() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            boolean isArchaeology = ARCHAEOLOGY_TABLES.stream().anyMatch(loc -> key.identifier().equals(loc));

            if (isArchaeology) {
                if(key.equals(Blocks.SUSPICIOUS_GRAVEL.getLootTable()) || key.equals(Blocks.SUSPICIOUS_SAND.getLootTable()))
                    tableBuilder.withPool(
                            LootPool.lootPool()
                                    .setRolls(ConstantValue.exactly(1))
                                    .when(LootItemRandomChanceCondition.randomChance(0.05f))
                                    .add(LootItem.lootTableItem(VExItems.ARCHAIC_EYE))
                    );
            } else {
                tableBuilder.withPool(
                        LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1))
                                .when(LootItemRandomChanceCondition.randomChance(0.1f))
                                .add(LootItem.lootTableItem(VExItems.ARCHAIC_EYE))
                );
            }

//            if (key.equals(Blocks.SUSPICIOUS_GRAVEL.getLootTable())) {
//                if (isArchaeology) {
//                    tableBuilder.withPool(
//                            LootPool.lootPool()
//                                    .setRolls(ConstantValue.exactly(1))
//                                    .when(LootItemRandomChanceCondition.randomChance(0.5f))
//                                    .add(LootItem.lootTableItem(VExItems.ARCHAIC_EYE))
//                    );
//                }
//            }
//
//            if (key.equals(Blocks.SUSPICIOUS_SAND.getLootTable())) {
//                if (isArchaeology) {
//                    tableBuilder.withPool(
//                            LootPool.lootPool()
//                                    .setRolls(ConstantValue.exactly(1))
//                                    .when(LootItemRandomChanceCondition.randomChance(0.5f))
//                                    .add(LootItem.lootTableItem(VExItems.ARCHAIC_EYE))
//                    );
//                }
//            }





        });
        VEx.LOGGER.info("Registering VEx events");
    }
}
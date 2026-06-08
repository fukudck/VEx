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
            boolean isArchaeology = ARCHAEOLOGY_TABLES.stream()
                    .anyMatch(loc -> key.identifier().equals(loc));

            if (!isArchaeology) return;

            // Inject into the existing pool instead of adding a new one.
            // This adds ARCHAIC_EYE as a weighted entry alongside vanilla items,
            // so only ONE item is drawn per roll total.
            tableBuilder.modifyPools(poolBuilder ->
                    poolBuilder.add(
                            LootItem.lootTableItem(VExItems.ARCHAIC_EYE)
                                    .setWeight(2) // tune weight relative to other entries
                                    .when(LootItemRandomChanceCondition.randomChance(0.9f))
                    )
            );
        });
    }
}
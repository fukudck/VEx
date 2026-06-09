package me.fukudck.vex.events;

import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.EnchantmentPredicate;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.predicates.TimeCheck;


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
            if (!key.identifier().equals(Identifier.withDefaultNamespace("blocks/creaking_heart"))) return;

            tableBuilder.modifyPools(poolBuilder ->
                    poolBuilder.add(
                            LootItem.lootTableItem(VExItems.AMBER_EYE)
                                    .setWeight(1)
                                    .when(TimeCheck.time(
                                            registries.lookupOrThrow(Registries.WORLD_CLOCK)
                                                    .getOrThrow(ResourceKey.create(Registries.WORLD_CLOCK,
                                                            Identifier.withDefaultNamespace("overworld"))),
                                            IntRange.range(13000, 23000)
                                    ).setPeriod(24000))
                                    .when(LootItemRandomChanceCondition.randomChance(0.3f))
                                    .when(MatchTool.toolMatches(ItemPredicate.Builder.item().withComponents(DataComponentMatchers.Builder.components().partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), MinMaxBounds.Ints.atLeast(1))))).build())).invert())
                    )

            );
        });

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
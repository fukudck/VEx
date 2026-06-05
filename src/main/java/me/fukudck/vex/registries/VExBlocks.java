package me.fukudck.vex.registries;

import eu.pb4.factorytools.api.item.MultiBlockItem;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.core.api.item.PolymerBlockItem;
import me.fukudck.vex.VEx;
import me.fukudck.vex.blocks.ExplosiveBlock;
import me.fukudck.vex.blocks.HealingBlock;
import me.fukudck.vex.blocks.Waystone;
import me.fukudck.vex.blocks.generic.VExCustomBlock;
import me.fukudck.vex.blocks.generic.VExRotatedPillarBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class VExBlocks {

    public static final ExplosiveBlock EXPLOSIVE_DIRT = register(
            "explosive_dirt",
            ExplosiveBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(1.5f),
            true
    );

    public static final HealingBlock HEALING_CRYSTAL = register(
            "healing_crystal",
            HealingBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(2f).lightLevel(s -> 7),
            true
    );

    public static final VExRotatedPillarBlock CONDENSED_OAK_LOG = register(
            "condensed_oak_log",
            VExRotatedPillarBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(2f),
            true
    );

    public static final VExCustomBlock FLUORITE_BLOCK = register(
            "fluorite_block",
            VExCustomBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2f),
            true
    );

    public static final VExCustomBlock RAW_FLUORITE_BLOCK = register(
            "raw_fluorite_block",
            VExCustomBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2f),
            true
    );

    public static final Waystone ANDESITE_WAYSTONE = register(
            "andesite_waystone",
            Waystone::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).sound(SoundType.STONE).lightLevel(s -> 15),
            true
    );

    private static <T extends Block> T register(
            String name,
            Function<BlockBehaviour.Properties, T> blockFactory,
            BlockBehaviour.Properties settings,
            boolean shouldRegisterItem
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);

        T block = blockFactory.apply(settings.setId(blockKey));

        if (shouldRegisterItem) {
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

            Item.Properties blockItemProps = new Item.Properties().setId(itemKey).useBlockDescriptionPrefix();

            PolymerBlockItem blockItem = new PolymerBlockItem(block, blockItemProps);

            Registry.register(BuiltInRegistries.ITEM, id, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, id , block);

    }
    public static void init() {
        VEx.LOGGER.info("Registering VEx blocks");
    }
}
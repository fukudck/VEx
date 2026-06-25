package me.fukudck.vex.registries;

import eu.pb4.factorytools.api.block.MultiBlock;
import eu.pb4.factorytools.api.item.MultiBlockItem;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import eu.pb4.polymer.core.api.item.PolymerBlockItem;
import me.fukudck.vex.VEx;
import me.fukudck.vex.blocks.AncientPortalFrame;
import me.fukudck.vex.blocks.ExplosiveBlock;
import me.fukudck.vex.blocks.DeformationEntranceBlock;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class VExBlocks {

    public static final ExplosiveBlock EXPLOSIVE_DIRT = register(
            "explosive_dirt",
            ExplosiveBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(1.5f),
            true,
            false
    );

    public static final HealingBlock HEALING_CRYSTAL = register(
            "healing_crystal",
            HealingBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(2f).lightLevel(s -> 7),
            true,
            false
    );

    public static final VExRotatedPillarBlock CONDENSED_OAK_LOG = register(
            "condensed_oak_log",
            VExRotatedPillarBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(2f),
            true,
            false
    );

    public static final VExCustomBlock FLUORITE_BLOCK = register(
            "fluorite_block",
            VExCustomBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2f),
            true,
            false
    );

    public static final VExCustomBlock RAW_FLUORITE_BLOCK = register(
            "raw_fluorite_block",
            VExCustomBlock::create,
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2f),
            true,
            false
    );

    public static final Waystone ANDESITE_WAYSTONE = register(
            "andesite_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.STONE).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone COPPER_WAYSTONE = register(
            "copper_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.COPPER).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone DEEPSLATE_WAYSTONE = register(
            "deepslate_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.DEEPSLATE_BRICKS).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone MOSSY_WAYSTONE = register(
            "mossy_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.STONE).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone NETHER_WAYSTONE = register(
            "nether_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.NETHER_BRICKS).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone PRISMARINE_WAYSTONE = register(
            "prismarine_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.STONE).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone QUARTZ_WAYSTONE = register(
            "quartz_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.STONE).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone RED_SAND_WAYSTONE = register(
            "red_sand_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.STONE).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone SAND_WAYSTONE = register(
            "sand_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.STONE).lightLevel(s -> 15),
            true,
            true
    );

    public static final Waystone TUFF_WAYSTONE = register(
            "tuff_waystone",
            Waystone::new,
            BlockBehaviour.Properties.of().sound(SoundType.TUFF_BRICKS).lightLevel(s -> 15),
            true,
            true
    );


    public static final DeformationEntranceBlock DEFORMATION_ENTRANCE = register(
            "deformation_entrance",
            DeformationEntranceBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(8.0f).lightLevel(s -> 7),
            true,
            false
    );
    public static final AncientPortalFrame ANCIENT_PORTAL_FRAME = register(
            "ancient_portal_frame",
            AncientPortalFrame::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.END_PORTAL_FRAME),
            true,
            false
    );

    private static <T extends Block> T register(
            String name,
            Function<BlockBehaviour.Properties, T> blockFactory,
            BlockBehaviour.Properties settings,
            boolean shouldRegisterItem,
            boolean isMultiBlock
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);

        T block = blockFactory.apply(settings.setId(blockKey));

        if (shouldRegisterItem) {
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

            Item.Properties blockItemProps = new Item.Properties().setId(itemKey).useBlockDescriptionPrefix();

            Item blockItem = isMultiBlock
                    ? new MultiBlockItem((MultiBlock & PolymerBlock) block, blockItemProps)
                    : new PolymerBlockItem(block, blockItemProps);

            Registry.register(BuiltInRegistries.ITEM, id, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, id , block);

    }
    public static void init() {
        VEx.LOGGER.info("Registering VEx blocks");
    }
}
package me.fukudck.vex.registries;

import eu.pb4.factorytools.api.item.MultiBlockItem;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.core.api.item.PolymerBlockItem;
import me.fukudck.vex.VEx;
import me.fukudck.vex.blocks.ExplosiveBlock;
import me.fukudck.vex.blocks.HealingBlock;
import me.fukudck.vex.blocks.Waystone;
import me.fukudck.vex.blocks.generic.GenericBlock;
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

    public static final ExplosiveBlock EXPLOSIVE_DIRT = registerTextured(
            "explosive_dirt",
            props -> new ExplosiveBlock(props, BlockModelType.FULL_BLOCK, "explosive_dirt"),
            BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(1.5f)
    );

    public static final HealingBlock HEALING_CRYSTAL = registerTextured(
            "healing_crystal",
            props -> new HealingBlock(props, BlockModelType.FULL_BLOCK, "healing_crystal"),
            BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(2f).lightLevel(s -> 7)
    );

    public static final RotatedPillarBlock CONDENSED_OAK_LOG = registerLog(
            "condensed_oak_log",
            BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(2f)
    );

    public static final GenericBlock FLUORITE_BLOCK = registerTextured(
            "fluorite_block",
            props -> new GenericBlock(props,BlockModelType.FULL_BLOCK,"fluorite_block"),
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2f)
    );

    public static final GenericBlock RAW_FLUORITE_BLOCK = registerTextured(
            "raw_fluorite_block",
            props -> new GenericBlock(props,BlockModelType.FULL_BLOCK,"raw_fluorite_block"),
            BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2f)
    );



    public static final Waystone ANDESITE_WAYSTONE = registerMultiBlock(
            "andesite_waystone",
            BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).sound(SoundType.STONE).lightLevel(s -> 15),
            Waystone::new
    );


    // ── PolymerTexturedBlock
    private static <T extends Block & PolymerTexturedBlock> T registerTextured(
            String name,
            Function<BlockBehaviour.Properties, T> factory,
            BlockBehaviour.Properties props
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);
        T block = factory.apply(props.setId(ResourceKey.create(Registries.BLOCK, id)));

        Registry.register(BuiltInRegistries.ITEM, id,
                new PolymerBlockItem(block,
                        new Item.Properties()
                                .setId(ResourceKey.create(Registries.ITEM, id))
                                .useBlockDescriptionPrefix()
                )
        );

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    // ── VExRotatedPillarBlock
    private static VExRotatedPillarBlock registerLog(String name, BlockBehaviour.Properties props) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);

        VExRotatedPillarBlock block = new VExRotatedPillarBlock(
                props.setId(ResourceKey.create(Registries.BLOCK, id)),
                name
        );

        Registry.register(BuiltInRegistries.ITEM, id,
                new PolymerBlockItem(block,
                        new Item.Properties()
                                .setId(ResourceKey.create(Registries.ITEM, id))
                                .useBlockDescriptionPrefix()
                )
        );

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    // ── MultiBlock
    private static Waystone registerMultiBlock(
            String name,
            BlockBehaviour.Properties props,
            Function<BlockBehaviour.Properties, Waystone> factory
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);
        Waystone block = factory.apply(props.setId(ResourceKey.create(Registries.BLOCK, id)));

        Registry.register(BuiltInRegistries.ITEM, id,
                new MultiBlockItem(block,
                        new Item.Properties()
                                .setId(ResourceKey.create(Registries.ITEM, id))
                                .useBlockDescriptionPrefix()
                )
        );

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    public static void init() {
        VEx.LOGGER.info("Registering VEx blocks");
    }
}
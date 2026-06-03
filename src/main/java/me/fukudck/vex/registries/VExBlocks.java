package me.fukudck.vex.registries;

import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.core.api.block.SimplePolymerBlock;
import eu.pb4.polymer.core.api.item.PolymerBlockItem;
import me.fukudck.vex.VEx;
import me.fukudck.vex.blocks.ExplosiveBlock;
import me.fukudck.vex.blocks.HealingBlock;
import me.fukudck.vex.blocks.generic.VExRotatedPillarBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class VExBlocks {

    public static final ExplosiveBlock EXPLOSIVE_DIRT = register(
            "explosive_dirt",
            props -> new ExplosiveBlock(props, BlockModelType.FULL_BLOCK, "explosive_dirt"),
            BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(1.5f)
    );

    public static final HealingBlock HEALING_CRYSTAL = register(
            "healing_crystal",
            props -> new HealingBlock(props, BlockModelType.FULL_BLOCK, "healing_crystal"),
            BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(2f).lightLevel(s -> 7)
    );


    public static final VExRotatedPillarBlock CONDENSED_OAK_LOG = register(
            "condensed_oak_log",
            BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(2f)
    );

    private static VExRotatedPillarBlock register(String name, BlockBehaviour.Properties props) {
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

    // factory nhận Properties (đã có id) → trả về block
    private static <T extends Block & PolymerTexturedBlock> T register(
            String name,
            Function<BlockBehaviour.Properties, T> factory,
            BlockBehaviour.Properties props
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(VEx.MOD_ID, name);

        // Gắn id vào Properties TRƯỚC khi factory tạo block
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

    public static void init() {
        VEx.LOGGER.info("Registering VEx blocks");
    }
}
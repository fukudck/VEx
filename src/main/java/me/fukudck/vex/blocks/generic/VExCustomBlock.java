package me.fukudck.vex.blocks.generic;

import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockModel;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import me.fukudck.vex.VEx;
import me.fukudck.vex.mixin.PropertiesAccessor;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public abstract class VExCustomBlock extends Block implements PolymerTexturedBlock {
    public VExCustomBlock(Properties settings) {
        super(settings);
    }

    public static VExCustomBlock create(Properties settings) {
        if (PolymerBlockResourceUtils.getBlocksLeft(BlockModelType.FULL_BLOCK) > 0) {
            return new TexturedBlock(settings);
        }
        return new VirtualBlock(settings);
    }

    public static class TexturedBlock extends VExCustomBlock implements PolymerTexturedBlock {
        private final BlockState state;
        public TexturedBlock(Properties settings) {
            super(settings);
            this.state = PolymerBlockResourceUtils.requestBlock(BlockModelType.FULL_BLOCK, PolymerBlockModel.of(
                    ((PropertiesAccessor) settings).getId().identifier().withPrefix("block/")));
        }

        @Override
        public BlockState getPolymerBlockState(BlockState blockState, PacketContext packetContext) {
            return this.state;
        }
    }

    public static class VirtualBlock extends VExCustomBlock implements FactoryBlock {
        public VirtualBlock(Properties settings) {
            super(settings);
        }

        @Override
        public BlockState getPolymerBlockState(BlockState blockState, PacketContext packetContext) {
            return Blocks.BARRIER.defaultBlockState();
        }

        @Override
        public @Nullable ElementHolder createElementHolder(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
            var model = new BlockModel();
            var element = ItemDisplayElementUtil.createSimple(this.asItem());
            element.setScale(new Vector3f(2));
            model.addElement(element);
            return model;
        }
    }
}

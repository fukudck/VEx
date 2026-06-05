package me.fukudck.vex.blocks.generic;

import eu.pb4.polymer.blocks.api.*;
import me.fukudck.vex.VEx;
import me.fukudck.vex.mixin.PropertiesAccessor;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

public class VExRotatedPillarBlock extends RotatedPillarBlock implements PolymerTexturedBlock {

    // 3 state riêng cho 3 trục
    private final BlockState polymerStateX;
    private final BlockState polymerStateY;
    private final BlockState polymerStateZ;

    public VExRotatedPillarBlock(Properties settings) {
        super(settings);

        Identifier model = ((PropertiesAccessor) settings).getId().identifier().withPrefix("block/");

        this.polymerStateY = PolymerBlockResourceUtils.requestBlock(
                BlockModelType.FULL_BLOCK,
                PolymerBlockModel.of(model)                          // trục Y = mặc định
        );
        this.polymerStateZ = PolymerBlockResourceUtils.requestBlock(
                BlockModelType.FULL_BLOCK,
                PolymerBlockModel.of(model, 90, 0)     // xoay X 90°
        );
        this.polymerStateX = PolymerBlockResourceUtils.requestBlock(
                BlockModelType.FULL_BLOCK,
                PolymerBlockModel.of(model, 90, 90)    // xoay X 90° + Y 90°
        );
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        Direction.Axis axis = state.getValue(AXIS);

        return switch (axis) {
            case X -> polymerStateX;
            case Z -> polymerStateZ;
            default -> polymerStateY;  // Y
        };
    }
}
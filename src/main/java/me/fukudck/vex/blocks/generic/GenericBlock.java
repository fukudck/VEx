package me.fukudck.vex.blocks.generic;

import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockModel;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import me.fukudck.vex.VEx;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class GenericBlock extends Block implements PolymerTexturedBlock {
    private final BlockState polymerBlockState;

    public GenericBlock(Properties settings, BlockModelType type, String modelID) {
        super(settings);
        this.polymerBlockState = PolymerBlockResourceUtils.requestBlock(
                type,
                PolymerBlockModel.of(Identifier.fromNamespaceAndPath(VEx.MOD_ID, "block/" + modelID))
        );
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {return this.polymerBlockState; }
}

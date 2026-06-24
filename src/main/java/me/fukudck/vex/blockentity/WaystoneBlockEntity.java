package me.fukudck.vex.blockentity;

import me.fukudck.vex.block.Waystone;
import me.fukudck.vex.registries.VExBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WaystoneBlockEntity extends BlockEntity {


    public WaystoneBlockEntity( BlockPos worldPosition, BlockState blockState) {
        super(VExBlockEntities.WAYSTONE_BLOCK_ENTITY, worldPosition, blockState);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        // VEx.LOGGER.info("preRemoveSideEffects called");
        if (level != null)
            Waystone.onRemoved(level, pos);
    }

}

package me.fukudck.vex.block;

import me.fukudck.vex.block.generic.VExCustomBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;

public class ExplosiveBlock extends VExCustomBlock.TexturedBlock  {

    public ExplosiveBlock(Properties settings) {
        super(settings);
    }

    public static ExplosiveBlock create(Properties settings) {
        return new ExplosiveBlock(settings);
    }


    // Khi player đào xong block này → nổ
    @Override
    public void playerDestroy(Level world, Player player, BlockPos pos,
                              BlockState state, net.minecraft.world.level.block.entity.BlockEntity be,
                              net.minecraft.world.item.ItemStack tool) {
        super.playerDestroy(world, player, pos, state, be, tool);

        if (!world.isClientSide()) {
            world.explode(null, pos.getX(), pos.getY(), pos.getZ(),
                    3.0f, Level.ExplosionInteraction.BLOCK);
        }
    }

}
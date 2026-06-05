package me.fukudck.vex.blocks;

import eu.pb4.polymer.blocks.api.*;
import eu.pb4.polymer.core.api.block.SimplePolymerBlock;
import me.fukudck.vex.VEx;
import me.fukudck.vex.blocks.generic.VExCustomBlock;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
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
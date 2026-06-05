package me.fukudck.vex.blocks;

import eu.pb4.polymer.blocks.api.*;
import me.fukudck.vex.blocks.generic.VExCustomBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class HealingBlock extends VExCustomBlock.TexturedBlock  {

    private static final int HEAL_INTERVAL = 40;
    private static final float HEAL_AMOUNT  = 2.0f; // 1 tim

    public HealingBlock(Properties settings) {
        super(settings);
    }

    public static HealingBlock create(Properties settings) {
        return new HealingBlock(settings);
    }

    @Override
    public void tick(BlockState state, net.minecraft.server.level.ServerLevel world,
                     BlockPos pos, net.minecraft.util.RandomSource random) {
        world.scheduleTick(pos, this, HEAL_INTERVAL);

        List<Player> players = world.getEntitiesOfClass(
                Player.class,
                new AABB(pos).inflate(3.0)
        );

        for (Player player : players) {
            if (player.getHealth() < player.getMaxHealth()) {
                player.heal(HEAL_AMOUNT);
            }
        }
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos,
                        BlockState oldState, boolean movedByPiston) {
        if (!world.isClientSide()) {
            world
                    .scheduleTick(pos, this, HEAL_INTERVAL);
        }
    }


}
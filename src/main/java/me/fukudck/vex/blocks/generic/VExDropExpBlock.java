package me.fukudck.vex.blocks.generic;

import me.fukudck.vex.blocks.ExplosiveBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;

public class VExDropExpBlock extends VExCustomBlock.TexturedBlock {
    private final IntProvider xpRange;

    public VExDropExpBlock(Properties settings, IntProvider xpRange) {
        super(settings);
        this.xpRange = xpRange;
    }

    public static VExDropExpBlock create(Properties settings, IntProvider xpRange) {
        return new VExDropExpBlock(settings, xpRange);
    }

    @Override
    public void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (dropExperience) {
            this.tryDropExperience(level, pos, tool, this.xpRange);
        }

    }
}
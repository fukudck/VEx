package me.fukudck.vex.deformation;

import me.fukudck.vex.registries.VExBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

public final class DeformationEndShipReplacer {
    private DeformationEndShipReplacer() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register(DeformationEndShipReplacer::replaceElytraFrames);
    }

    private static void replaceElytraFrames(ServerLevel level, LevelChunk chunk, boolean newChunk) {
        if (level.dimension() != Level.END) {
            return;
        }

        ChunkPos chunkPos = chunk.getPos();
        AABB bounds = new AABB(
                chunkPos.getMinBlockX(), level.getMinY(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1, level.getMaxY(), chunkPos.getMaxBlockZ() + 1
        ).inflate(2.0);

        for (ItemFrame frame : level.getEntitiesOfClass(ItemFrame.class, bounds,
                frame -> frame.isAlive() && frame.getItem().is(Items.ELYTRA))) {
            BlockPos framePos = frame.blockPosition();
            BlockPos supportPos = framePos.relative(frame.getDirection().getOpposite());
            if (!looksLikeEndShip(level.getBlockState(supportPos))) {
                continue;
            }

            level.setBlock(framePos, VExBlocks.DEFORMATION_ENTRANCE.defaultBlockState(), 3);
            frame.discard();
        }
    }

    private static boolean looksLikeEndShip(BlockState state) {
        return state.is(Blocks.PURPUR_BLOCK)
                || state.is(Blocks.PURPUR_PILLAR)
                || state.is(Blocks.PURPUR_SLAB)
                || state.is(Blocks.END_STONE_BRICKS);
    }
}
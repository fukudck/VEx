package me.fukudck.vex.deformation;

import me.fukudck.vex.VEx;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class DeformationDungeonGenerator {
    private DeformationDungeonGenerator() {
    }

    public static boolean generateStartingRoom(ServerLevel level, DeformationRunData.RunRecord run) {
        BlockPos origin = run.dungeonOrigin();
        forceArea(level, origin, true);
        clearRunArea(level, origin);

        Identifier templateId = Identifier.fromNamespaceAndPath(VEx.MOD_ID,
                "dungeon/starting_point/" + Math.max(1, Math.min(9, run.startingRoom())));
        StructureTemplate template = level.getStructureManager().get(templateId).orElse(null);
        if (template == null) {
            VEx.LOGGER.warn("Missing Deformation starting room template: {}", templateId);
            createFallbackRoom(level, origin);
            return false;
        }

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setMirror(Mirror.NONE)
                .setRotation(Rotation.NONE)
                .setIgnoreEntities(false)
                .setFinalizeEntities(true)
                .setKnownShape(true);
        boolean placed = template.placeInWorld(level, origin, origin, settings, RandomSource.create(level.getSeed() ^ origin.asLong()), 3);
        if (!placed) {
            createFallbackRoom(level, origin);
        }
        return placed;
    }

    public static BlockPos landingPos(DeformationRunData.RunRecord run) {
        return run.dungeonOrigin().offset(8, 2, 8);
    }

    public static boolean hasGeneratedBlocks(ServerLevel level, DeformationRunData.RunRecord run) {
        BlockPos origin = run.dungeonOrigin();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -1, -4), origin.offset(24, 20, 24))) {
            if (!level.getBlockState(pos).isAir()) {
                return true;
            }
        }
        return false;
    }

    public static void removeRun(ServerLevel level, DeformationRunData.RunRecord run) {
        BlockPos origin = run.dungeonOrigin();
        clearRunArea(level, origin);
        forceArea(level, origin, false);
    }

    private static void forceArea(ServerLevel level, BlockPos origin, boolean forced) {
        ChunkPos min = new ChunkPos((origin.getX() - 16) >> 4, (origin.getZ() - 16) >> 4);
        ChunkPos max = new ChunkPos((origin.getX() + 96) >> 4, (origin.getZ() + 96) >> 4);
        for (int x = min.x(); x <= max.x(); x++) {
            for (int z = min.z(); z <= max.z(); z++) {
                level.setChunkForced(x, z, forced);
            }
        }
    }

    private static void clearRunArea(ServerLevel level, BlockPos origin) {
        clearVolume(level, origin.offset(-16, -8, -16), origin.offset(96, 48, 96));
    }

    private static void clearVolume(ServerLevel level, BlockPos from, BlockPos to) {
        int minY = Math.max(level.getMinY(), Math.min(from.getY(), to.getY()));
        int maxY = Math.min(level.getMaxY() - 1, Math.max(from.getY(), to.getY()));
        if (minY > maxY) {
            return;
        }
        BlockPos clampedFrom = new BlockPos(Math.min(from.getX(), to.getX()), minY, Math.min(from.getZ(), to.getZ()));
        BlockPos clampedTo = new BlockPos(Math.max(from.getX(), to.getX()), maxY, Math.max(from.getZ(), to.getZ()));
        BlockPos.betweenClosed(clampedFrom, clampedTo).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2));
    }

    private static void createFallbackRoom(ServerLevel level, BlockPos origin) {
        BlockState floor = Blocks.END_STONE_BRICKS.defaultBlockState();
        for (int x = -6; x <= 18; x++) {
            for (int z = -6; z <= 18; z++) {
                level.setBlock(origin.offset(x, -1, z), floor, 3);
                level.setBlock(origin.offset(x, 0, z), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(origin.offset(x, 1, z), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(origin.offset(x, 2, z), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }
}
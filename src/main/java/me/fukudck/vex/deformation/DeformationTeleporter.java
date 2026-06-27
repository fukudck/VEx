package me.fukudck.vex.deformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public final class DeformationTeleporter {
    private DeformationTeleporter() {
    }

    public static boolean enter(ServerPlayer player, BlockPos entrancePos) {
        MinecraftServer server = player.level().getServer();
        ServerLevel target = server.getLevel(DeformationIds.DIMENSION);
        if (target == null) {
            player.sendSystemMessage(Component.translatable("chat.vex.init_error.dimension_does_not_exist")
                    .withStyle(ChatFormatting.RED));
            return false;
        }

        DeformationRunData runData = DeformationRunData.get(server);
        DeformationRunData.RunRecord run = runData.getOrCreateRun(player, entrancePos);
        if (!run.generated() || !DeformationDungeonGenerator.hasGeneratedBlocks(target, run)) {
            DeformationDungeonGenerator.generateStartingRoom(target, run);
            runData.markGenerated(player);
        }

        BlockPos landingPos = DeformationDungeonGenerator.landingPos(run);
        Vec3 center = landingPos.getBottomCenter();
        player.teleportTo(target, center.x(), center.y(), center.z(), Set.of(), player.getYRot(), player.getXRot(), false);
        target.playSound(null, landingPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.75f);
        target.sendParticles(ParticleTypes.PORTAL, center.x(), center.y() + 1.0, center.z(), 64, 0.8, 0.8, 0.8, 0.15);
        player.sendSystemMessage(Component.translatable("chat.vex.entrance_message.1"));
        return true;
    }

    public static boolean leave(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        ServerLevel end = server.getLevel(Level.END);
        if (end == null) {
            return false;
        }

        DeformationRunData runData = DeformationRunData.get(server);
        DeformationRunData.RunRecord run = runData.getRun(player);
        BlockPos targetPos = run != null ? run.entrancePos().above() : new BlockPos(100, 50, 0);
        if (run != null) {
            ServerLevel deformation = server.getLevel(DeformationIds.DIMENSION);
            if (deformation != null) {
                DeformationDungeonGenerator.removeRun(deformation, run);
            }
            runData.clearRun(player);
        }

        Vec3 center = targetPos.getBottomCenter();
        player.teleportTo(end, center.x(), center.y(), center.z(), Set.of(), player.getYRot(), player.getXRot(), false);
        end.playSound(null, targetPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
        return true;
    }
}
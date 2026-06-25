package me.fukudck.vex.deformation;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class DeformationRuntime {
    private static final Map<UUID, Integer> END_FEVER = new HashMap<>();
    private static int ticker;

    private DeformationRuntime() {
    }

    public static void register() {
        DeformationEndShipReplacer.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ticker++;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickPlayer(player);
            }
            if (ticker % 200 == 0) {
                END_FEVER.keySet().removeIf(uuid -> server.getPlayerList().getPlayer(uuid) == null);
            }
        });
    }

    public static int getEndFever(ServerPlayer player) {
        return END_FEVER.getOrDefault(player.getUUID(), 0);
    }

    public static void resetEndFever(ServerPlayer player) {
        END_FEVER.remove(player.getUUID());
    }

    private static void tickPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        UUID uuid = player.getUUID();
        int fever = END_FEVER.getOrDefault(uuid, 0);
        boolean flyingInEnd = level.dimension() == Level.END && player.isFallFlying();

        if (flyingInEnd) {
            fever = Math.min(150000, fever + 150);
            if (ticker % 40 == 0) {
                player.sendSystemMessage(Component.translatable("chat.vex.end_fever.warning").withStyle(ChatFormatting.DARK_PURPLE));
            }
        } else if (fever > 0) {
            fever = Math.max(0, fever - 75);
        }

        if (fever > 90000 && ticker % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1, false, false));
            level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.35, 0.45, 0.35, 0.02);
        } else if (fever > 60000 && ticker % 40 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0, false, false));
        } else if (fever > 9000 && ticker % 100 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, false));
        }

        if (fever <= 0) {
            END_FEVER.remove(uuid);
        } else {
            END_FEVER.put(uuid, fever);
        }
    }
}
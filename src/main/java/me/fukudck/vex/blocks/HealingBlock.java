package me.fukudck.vex.blocks;

import eu.pb4.polymer.blocks.api.*;
import me.fukudck.vex.VEx;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class HealingBlock extends Block implements PolymerTexturedBlock {
    private final BlockState polymerBlockState;

    // Tick interval: 20 tick = 1 giây, 40 tick = 2 giây
    private static final int HEAL_INTERVAL = 40;
    private static final float HEAL_AMOUNT  = 2.0f; // 1 tim

    public HealingBlock(Properties settings, BlockModelType type, String modelID) {
        super(settings);
        this.polymerBlockState = PolymerBlockResourceUtils.requestBlock(
                type,
                PolymerBlockModel.of(Identifier.fromNamespaceAndPath(VEx.MOD_ID, "block/" + modelID))
        );
    }

    // randomTick không đủ ổn định → dùng tick() thông thường
    @Override
    public void tick(BlockState state, net.minecraft.server.level.ServerLevel world,
                     BlockPos pos, net.minecraft.util.RandomSource random) {
        // Lên lịch tick tiếp theo
        world.scheduleTick(pos, this, HEAL_INTERVAL);

        // Tìm player trong vòng 3 block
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

    // Khi block được đặt lần đầu → đăng ký tick đầu tiên
    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos,
                        BlockState oldState, boolean movedByPiston) {
        if (!world.isClientSide()) {
            world
                    .scheduleTick(pos, this, HEAL_INTERVAL);
        }
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        return this.polymerBlockState;
    }
}
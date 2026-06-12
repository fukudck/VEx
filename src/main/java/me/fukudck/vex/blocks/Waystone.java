package me.fukudck.vex.blocks;

import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.block.MultiBlock;
import eu.pb4.factorytools.api.util.LazyItemStack;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.attachment.HolderAttachment;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import me.fukudck.vex.VEx;
import me.fukudck.vex.entity.block.WaystoneBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import me.fukudck.vex.gui.ViewerUtil;
import me.fukudck.vex.storage.PlayerData;
import me.fukudck.vex.storage.WaystoneRecord;
import me.fukudck.vex.storage.WaystoneStorage;
import me.fukudck.vex.util.HashUtil;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;


public class Waystone extends MultiBlock implements FactoryBlock, EntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public Waystone(Properties settings) {
        super(1, 2, 1, settings.strength(3f));
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public float getExplosionResistance() {
        return 1200;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter world, BlockPos pos) {
        if (!(player instanceof ServerPlayer serverPlayer)
                || !(world instanceof Level level)
                || level.getServer() == null) {
            return super.getDestroyProgress(state, player, world, pos);
        }
        BlockPos centerPos = getCenter(state, pos);
        WaystoneRecord record = WaystoneStorage.getServerState(level.getServer())
                .getWaystone(HashUtil.getHash(centerPos.immutable(), level.dimension()));

        // Unclaimed or unprotected: anyone can break
        if (record == null || !record.getAccessSettings().isProtected()) {
            return super.getDestroyProgress(state, player, world, pos);
        }
        // Protected: only owner and ops can break
        if (record.canPlayerEdit(serverPlayer)) {
            return super.getDestroyProgress(state, player, world, pos);
        }
        return 0;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public ElementHolder createElementHolder(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
        if (!isCenter(initialBlockState)) return null;
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(initialBlockState.getBlock());
        return new Model(Identifier.fromNamespaceAndPath(blockId.getNamespace(), "block/" + blockId.getPath()));
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        return Blocks.BARRIER.defaultBlockState();
    }

    public static void onRemoved(Level world, BlockPos pos) {
        MinecraftServer server = world.getServer();
        assert server != null;

        WaystoneStorage storage = WaystoneStorage.getServerState(server);
        WaystoneRecord record = storage.getWaystone(HashUtil.getHash(pos.immutable(), world.dimension()));

        if (record != null) {
            storage.destroyWaystone(record);
        }
    }

    @Override
    public boolean forceLightUpdates(BlockState blockState) {
        return isCenter(blockState);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return super.useWithoutItem(state, world, pos, player, hit);
        }

        BlockPos centerPos = getCenter(state, pos);
        MinecraftServer server = world.getServer();
        assert server != null;

        WaystoneStorage storage = WaystoneStorage.getServerState(server);
        PlayerData playerData = WaystoneStorage.getPlayerState(serverPlayer);

        String waystoneHash = HashUtil.getHash(centerPos.immutable(), world.dimension());
        WaystoneRecord record = storage.getWaystone(waystoneHash);
        boolean newlyClaimed = record == null;

        if (newlyClaimed) {
            // First right-click claims the waystone for this player
            record = storage.createWaystone(centerPos, world, serverPlayer);
            if (record == null) return InteractionResult.FAIL;
            player.sendSystemMessage(Component
                    .translatable("message.vex.waystone.claimed",
                            record.getWaystoneText().copy().withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD))
                    .withStyle(ChatFormatting.GREEN));
        } else if (!playerData.discoveredWaystones.contains(waystoneHash)) {
            playerData.discoveredWaystones.add(waystoneHash);
            player.sendSystemMessage(Component
                    .translatable("message.vex.waystone.discovered",
                            record.getWaystoneText().copy().withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD))
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }

        ViewerUtil.openGui(serverPlayer, record);
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        if (isCenter(blockState)) {
            return new WaystoneBlockEntity(worldPosition, blockState);
        } else
            return null;
    }

    public static final class Model extends BlockModel {

        private final ItemDisplayElement main;

        public Model(Identifier modelId) {
            this.main = ItemDisplayElementUtil.createSimple(ItemDisplayElementUtil.getModel(modelId).get());
            this.main.setScale(new Vector3f(1f));
            this.main.setTranslation(new Vector3f(0, 0, 0));
            this.main.setDisplaySize(2, 2);
            this.addElement(this.main);
        }

        @Override
        public void notifyUpdate(HolderAttachment.UpdateType updateType) {}
    }
}

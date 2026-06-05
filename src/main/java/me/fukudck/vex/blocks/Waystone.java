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
import me.fukudck.vex.storage.WaystoneRecord;
import me.fukudck.vex.storage.WaystoneStorage;
import me.fukudck.vex.util.HashUtil;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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

import java.util.Locale;

import static me.fukudck.vex.VEx.MOD_ID;

public class Waystone extends MultiBlock implements FactoryBlock, EntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public Waystone(Properties settings) {
        super(1, 2, 1, settings);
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

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public ElementHolder createElementHolder(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
        return isCenter(initialBlockState) ? new Model() : null;
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        return Blocks.BARRIER.defaultBlockState();
    }

    @Override
    protected void onPlacedMultiBlock(Level world, BlockPos pos, BlockState state, Player player, ItemStack stack) {
        if (isCenter(state)) {
            createWaystone(pos, world, player);
        }
    }

    private static void createWaystone(BlockPos pos, Level world, Player player) {
        assert world.getServer() != null;
        WaystoneStorage storage = WaystoneStorage.getServerState(world.getServer());
        storage.createWaystone(pos, world, player);
    }

    public static void onRemoved(Level world, BlockPos pos) {
        MinecraftServer server = world.getServer();
        assert server != null;

        WaystoneStorage storage = WaystoneStorage.getServerState(server);
        WaystoneRecord record = storage.getWaystone(HashUtil.getHash(pos.immutable(), world.dimension()).toLowerCase(Locale.ROOT));

        if (record != null) {
            storage.destroyWaystone(record);
        }
    }




    private static WaystoneRecord getWaystone(BlockPos pos, ServerLevel world) {
        WaystoneStorage storage = WaystoneStorage.getServerState(world.getServer());
        return storage.getWaystone(HashUtil.getHash(pos, world.dimension()));
    }



    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() && world.getBlockEntity(getCenter(state, pos)) instanceof WaystoneBlockEntity wbe) {
            MinecraftServer server = world.getServer();
            assert server != null;

            // Dùng getCenter() thay vì pos trực tiếp
            BlockPos centerPos = getCenter(state, pos);

            WaystoneStorage storage = WaystoneStorage.getServerState(server);
            WaystoneRecord record = storage.getWaystone(HashUtil.getHash(centerPos.immutable(), world.dimension()));

            if (record == null) {
                player.sendSystemMessage(Component.literal("§cWaystone not found!"));
                return InteractionResult.FAIL;
            }

            player.sendSystemMessage(Component.literal("§6[Waystone]§r Record: " + record.getHash()));
            player.sendSystemMessage(Component.literal("Owner name: " + record.getOwnerName()));
            player.sendSystemMessage(Component.literal("Waystone name: " + record.getWaystoneName()));
            player.sendSystemMessage(Component.literal("Pos: " + record.getPos()));
            player.sendSystemMessage(Component.literal("World: " + record.getWorldKey()));

            return InteractionResult.SUCCESS_SERVER;
        }

        return super.useWithoutItem(state, world, pos, player, hit);
    }

    @Override
    public @org.jspecify.annotations.Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {

        if (isCenter(blockState)) {
            return new WaystoneBlockEntity(worldPosition, blockState);
        } else
            return null;
    }


    public static final class Model extends BlockModel {

        private static final LazyItemStack MODEL = ItemDisplayElementUtil.getModel(
                Identifier.fromNamespaceAndPath(MOD_ID, "block/andesite_waystone")
        );

        private final ItemDisplayElement main;

        public Model() {
            this.main = ItemDisplayElementUtil.createSimple(MODEL.get());
            this.main.setScale(new Vector3f(1f));
            this.main.setTranslation(new Vector3f(0, 0, 0));
            this.main.setDisplaySize(2, 2);
            this.addElement(this.main);
        }

        @Override
        public void notifyUpdate(HolderAttachment.UpdateType updateType) {}
    }
}
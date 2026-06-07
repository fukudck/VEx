package me.fukudck.vex.blocks;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import me.fukudck.vex.VEx;
import me.fukudck.vex.blocks.generic.VExCustomBlock;
import me.fukudck.vex.entity.block.AncientPortalFrameEntity;
import me.fukudck.vex.items.VExEnderEye;
import me.fukudck.vex.registries.VExBlocks;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.joml.Vector3f;

import static me.fukudck.vex.VEx.MOD_ID;

public class AncientPortalFrame extends VExCustomBlock.TexturedBlock implements EntityBlock, FactoryBlock {
    public static final BooleanProperty HAS_EYE = BlockStateProperties.EYE;
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    // Declare Voxel Shapes (BASE = no eye, EYE = only eye, FULL = both)
    protected static final VoxelShape BASE_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D);
    protected static final VoxelShape EYE_SHAPE = Block.box(4.0D, 13.0D, 4.0D, 12.0D, 16.0D, 12.0D);
    protected static final VoxelShape FULL_SHAPE = Shapes.or(BASE_SHAPE, EYE_SHAPE);

    // Shape of the portal:
    //      v   v   v
    //   >            <
    //   >            <
    //   >            <
    //     ^   ^   ^
    public static BlockPattern getCompletedPortalShape(boolean isCompleted) {
        Predicate<Object> hasEyePredicate = (property) ->  property.equals(true) || !isCompleted;
        return BlockPatternBuilder.start()
                .aisle("?vvv?", ">???<", ">???<", ">???<", "?^^^?")
                .where('?', BlockInWorld.hasState(BlockStatePredicate.ANY))

                .where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(VExBlocks.ANCIENT_PORTAL_FRAME)
                        .where(HAS_EYE, hasEyePredicate)
                        .where(FACING, Predicates.equalTo(Direction.SOUTH))
                        .or(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME)
                                .where(HAS_EYE, hasEyePredicate)
                                .where(FACING, Predicates.equalTo(Direction.SOUTH)))))

                .where('>', BlockInWorld.hasState(BlockStatePredicate.forBlock(VExBlocks.ANCIENT_PORTAL_FRAME)
                        .where(HAS_EYE, hasEyePredicate)
                        .where(FACING, Predicates.equalTo(Direction.WEST))
                        .or(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME)
                                .where(HAS_EYE, hasEyePredicate)
                                .where(FACING, Predicates.equalTo(Direction.WEST)))))

                .where('v', BlockInWorld.hasState(BlockStatePredicate.forBlock(VExBlocks.ANCIENT_PORTAL_FRAME)
                        .where(HAS_EYE, hasEyePredicate)
                        .where(FACING, Predicates.equalTo(Direction.NORTH))
                        .or(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME)
                                .where(HAS_EYE, hasEyePredicate)
                                .where(FACING, Predicates.equalTo(Direction.NORTH)))))

                .where('<', BlockInWorld.hasState(BlockStatePredicate.forBlock(VExBlocks.ANCIENT_PORTAL_FRAME)
                        .where(HAS_EYE, hasEyePredicate)
                        .where(FACING, Predicates.equalTo(Direction.EAST))
                        .or(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME)
                                .where(HAS_EYE, hasEyePredicate)
                                .where(FACING, Predicates.equalTo(Direction.EAST)))))

                .build();
    }


    public AncientPortalFrame(Properties props) {
        super(props.of()
                .mapColor(MapColor.COLOR_GREEN)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(SoundType.GLASS)
                .lightLevel((p_152690_) -> 1)
                .strength(-1.0F, 3600000.0F)
                .noLootTable()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(VEx.MOD_ID, "ancient_portal_frame"))));
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HAS_EYE, Boolean.FALSE));
    }

    public VoxelShape getShape(BlockState state, BlockGetter blockReader, BlockPos pos, CollisionContext context) {
        return state.getValue(HAS_EYE) ? FULL_SHAPE : BASE_SHAPE;
    }

    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public BlockState getStateForPlacement(BlockPlaceContext useContext) {
        return this.defaultBlockState().setValue(FACING, useContext.getHorizontalDirection().getOpposite()).setValue(HAS_EYE, Boolean.FALSE);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateBuilder) {
        stateBuilder.add(HAS_EYE).add(FACING);
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        // Always hide the vanilla eye client-side; our own eye is rendered on top via an ElementHolder instead
        return Blocks.END_PORTAL_FRAME.defaultBlockState()
                .setValue(net.minecraft.world.level.block.EndPortalFrameBlock.FACING, state.getValue(FACING))
                .setValue(net.minecraft.world.level.block.EndPortalFrameBlock.HAS_EYE, state.getValue(HAS_EYE));

//        return Blocks.BARRIER.defaultBlockState();
    }

    @Override
    public @Nullable ElementHolder createElementHolder(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
        return new EyeModel(world, pos, initialBlockState);
    }

    @Override
    public boolean tickElementHolder(ServerLevel world, BlockPos pos, BlockState state) {
        // Needed so EyeModel.onTick() runs and pushes eye changes to already-watching players,
        // not just to players (re)joining who get a fresh spawn packet with the current item
        return true;
    }

    public static final class EyeModel extends BlockModel {
        private final ServerLevel world;
        private final BlockPos pos;
        private final ItemDisplayElement eye;
        private @Nullable String renderedEye;

        public EyeModel(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
            this.world = world;
            this.pos = pos;
            this.eye = ItemDisplayElementUtil.createSimple();
            this.eye.setScale(new Vector3f(1f));
            this.eye.setTranslation(new Vector3f(0, 0, 0));
            this.addElement(this.eye);
            this.updateEye(initialBlockState);
        }

        @Override
        public void onTick() {
            super.onTick();
            if (this.isTimeForMediumUpdate()) {
                this.updateEye(this.blockState());
            }
        }

        private void updateEye(BlockState state) {
            if (!state.is(VExBlocks.ANCIENT_PORTAL_FRAME) || !state.getValue(HAS_EYE)) {
                if (this.renderedEye != null) {
                    this.renderedEye = null;
                    this.eye.setItem(ItemStack.EMPTY);
                }
                return;
            }

            if (this.world.getBlockEntity(this.pos) instanceof AncientPortalFrameEntity frameEntity
                    && !frameEntity.getEye().equals(this.renderedEye)) {
                this.renderedEye = frameEntity.getEye();
                if (frameEntity.isEmpty()) {
                    this.eye.setItem(ItemStack.EMPTY);
                } else {
                    Identifier modelId = Identifier.fromNamespaceAndPath(VEx.MOD_ID, "block/" + frameEntity.getEye());
                    this.eye.setItem(ItemDisplayElementUtil.getModelCopy(modelId));
                }
            }
        }
    }

    public static boolean isFrameAbsent(Level levelIn, UseOnContext itemUse, BlockPos pos) {
        BlockPattern.BlockPatternMatch blockpattern$patternhelper = getCompletedPortalShape(false).find(levelIn, pos);

        if (blockpattern$patternhelper != null) {
            BlockPos frontTopLeft = blockpattern$patternhelper.getFrontTopLeft().offset(-4, 0, -4);

            for (int i = 0; i < 5; ++i) {
                for (int j = 0; j < 5; ++j) {
                    BlockPos blockPos = frontTopLeft.offset(i, 0, j);
                    BlockEntity blockEntity = levelIn.getBlockEntity(blockPos);

                    if (blockEntity instanceof AncientPortalFrameEntity ancientPortalFrameEntity) {
                        if (!ancientPortalFrameEntity.isEmpty() && ancientPortalFrameEntity.getEyeItem().equals(itemUse.getItemInHand().getItem())) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        AncientPortalFrameEntity ancientPortalFrameEntity = new AncientPortalFrameEntity(blockPos, blockState);
        ancientPortalFrameEntity.setEye(VExEnderEye.eyePlaced);
        return ancientPortalFrameEntity;
    }
}

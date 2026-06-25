package me.fukudck.vex.blocks;

import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockModel;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.attachment.HolderAttachment;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import me.fukudck.vex.VEx;
import me.fukudck.vex.deformation.DeformationTeleporter;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class DeformationEntranceBlock extends Block implements PolymerTexturedBlock, FactoryBlock {
    private final BlockState polymerState;

    public DeformationEntranceBlock(Properties settings) {
        super(settings);
        this.polymerState = PolymerBlockResourceUtils.requestBlock(BlockModelType.FULL_BLOCK, PolymerBlockModel.of(
                Identifier.fromNamespaceAndPath(VEx.MOD_ID, "block/deformation_entrance_block")));
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        return this.polymerState;
    }

    @Override
    public @Nullable ElementHolder createElementHolder(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
        return new Model();
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            return DeformationTeleporter.enter(serverPlayer, pos) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }

    public static final class Model extends BlockModel {
        private final ItemDisplayElement button;

        public Model() {
            this.button = ItemDisplayElementUtil.createSimple(ItemDisplayElementUtil
                    .getModel(Identifier.fromNamespaceAndPath(VEx.MOD_ID, "block/deformation_entrance_passive")).get());
            this.button.setScale(new Vector3f(1f));
            this.button.setDisplaySize(1, 1);
            this.addElement(this.button);
        }

        @Override
        public void notifyUpdate(HolderAttachment.UpdateType updateType) {
        }
    }
}
package me.fukudck.vex.items;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class FluoriteItem extends SimplePolymerItem {

    public FluoriteItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        if (!world.isClientSide()) {
            player.sendSystemMessage(Component.literal("Hello!"));
        }

        return InteractionResult.PASS;
    }
}
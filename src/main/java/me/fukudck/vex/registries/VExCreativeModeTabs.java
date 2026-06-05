package me.fukudck.vex.registries;

import me.fukudck.vex.VEx;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class VExCreativeModeTabs {
    public static final CreativeModeTab FLUORITE_ITEM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(VEx.MOD_ID, "fluorite_items"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(VExItems.FLUORITE))
                    .title(Component.translatable("creative_mode.tab.fluorite"))
                    .displayItems((parameters, output) -> {
                        output.accept(VExItems.FLUORITE);
                        output.accept(VExItems.RAW_FLUORITE);
                        output.accept(VExBlocks.EXPLOSIVE_DIRT);
                        output.accept(VExBlocks.HEALING_CRYSTAL);

                    }).build());

    public static void register() {
        VEx.LOGGER.info("Registering VEx Creative Tab");

    }
}

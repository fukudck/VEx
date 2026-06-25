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
                        output.accept(VExItems.DEFORMATION_KEY);
                        output.accept(VExItems.TRANSGRESSION_ARMOR_TRIM);

                        output.accept(VExItems.AMBER_EYE);
                        output.accept(VExItems.ELDER_EYE);
                        output.accept(VExItems.AQUATIC_EYE);
                        output.accept(VExItems.BOUND_EYE);
                        output.accept(VExItems.ARCHAIC_EYE);
                        output.accept(VExItems.ELDRITCH_EYE);
                        output.accept(VExItems.CHIMERIC_EYE);
                        output.accept(VExItems.CREEPING_EYE);
                        output.accept(VExItems.CURIOUS_EYE);
                        output.accept(VExItems.FORGED_EYE);
                        output.accept(VExItems.GOLDEN_EYE);
                        output.accept(VExItems.OMINOUS_EYE);
                        output.accept(VExItems.OPULENT_EYE);
                        output.accept(VExItems.QUEENS_EYE);
                        output.accept(VExItems.SPELLBOUND_EYE);
                        output.accept(VExItems.WITHERED_EYE);

                        output.accept(VExBlocks.EXPLOSIVE_DIRT);
                        output.accept(VExBlocks.HEALING_CRYSTAL);
                        output.accept(VExBlocks.DEFORMATION_ENTRANCE);

                    }).build());

    public static void register() {
        VEx.LOGGER.info("Registering VEx Creative Tab");

    }
}

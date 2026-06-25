package me.fukudck.vex.registries;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import me.fukudck.vex.VEx;
import me.fukudck.vex.items.FluoriteItem;
import me.fukudck.vex.items.VExEnderEye;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class VExItems {

    public static final FluoriteItem FLUORITE = registerItem(
            "fluorite",
            FluoriteItem::new,
            new SimplePolymerItem.Properties()
    );
    
    public static final FluoriteItem RAW_FLUORITE = registerItem(
            "raw_fluorite",
            FluoriteItem::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye AMBER_EYE = registerItem(
            "amber_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye AQUATIC_EYE = registerItem(
            "aquatic_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye ARCHAIC_EYE = registerItem(
            "archaic_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye BOUND_EYE = registerItem(
            "bound_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye CHIMERIC_EYE = registerItem(
            "chimeric_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye CREEPING_EYE = registerItem(
            "creeping_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye CURIOUS_EYE = registerItem(
            "curious_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye ELDER_EYE = registerItem(
            "elder_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye ELDRITCH_EYE = registerItem(
            "eldritch_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye FORGED_EYE = registerItem(
            "forged_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye GOLDEN_EYE = registerItem(
            "golden_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye OMINOUS_EYE = registerItem(
            "ominous_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye OPULENT_EYE = registerItem(
            "opulent_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye QUEENS_EYE = registerItem(
            "queens_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye SPELLBOUND_EYE = registerItem(
            "spellbound_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );

    public static final VExEnderEye WITHERED_EYE = registerItem(
            "withered_eye",
            VExEnderEye::new,
            new SimplePolymerItem.Properties()
    );





    public static final SimplePolymerItem DEFORMATION_KEY = registerItem(
            "deformation_key",
            SimplePolymerItem::new,
            new SimplePolymerItem.Properties()
    );

    public static final SimplePolymerItem TRANSGRESSION_ARMOR_TRIM = registerItem(
            "transgression_armor_trim",
            SimplePolymerItem::new,
            new SimplePolymerItem.Properties()
    );

    // Dùng chung cho mọi item kế thừa SimplePolymerItem
    private static <T extends SimplePolymerItem> T registerItem(
            String name,
            Function<SimplePolymerItem.Properties, T> factory,
            SimplePolymerItem.Properties props
    ) {
        ResourceKey<Item> itemKey = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(VEx.MOD_ID, name)
        );

        T item = factory.apply(props.setId(itemKey));

        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }

    public static void init() {
        VEx.LOGGER.info("Registering VEx items");

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(FLUORITE);
            output.accept(RAW_FLUORITE);
            output.accept(DEFORMATION_KEY);
            output.accept(TRANSGRESSION_ARMOR_TRIM);
        });
    }
}
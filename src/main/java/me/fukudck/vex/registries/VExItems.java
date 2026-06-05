package me.fukudck.vex.registries;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import me.fukudck.vex.VEx;
import me.fukudck.vex.items.FluoriteItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;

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
        });
    }
}
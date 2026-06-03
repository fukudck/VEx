package me.fukudck.vex.old_code;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import me.fukudck.vex.VEx;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class CustomItems {

    public static final SimplePolymerItem FLUORITE = register("fluorite", SimplePolymerItem::new, new SimplePolymerItem.Properties());



    public static <T extends SimplePolymerItem> T register(String name, Function<SimplePolymerItem.Properties, T> itemFactory, SimplePolymerItem.Properties settings) {
        // Create the item key.
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(VEx.MOD_ID, name));

        // Create the item instance.
        T item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }

    public static void registerModItems() {
        VEx.LOGGER.info("Registering ModItems");
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(FLUORITE);
        });
    }
}

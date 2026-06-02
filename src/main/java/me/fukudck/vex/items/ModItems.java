package me.fukudck.vex.items;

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

public class ModItems {

    public static final SimplePolymerItem FLUORITE = registerItem("fluorite", SimplePolymerItem::new);

    private static SimplePolymerItem registerItem(String name, Function<SimplePolymerItem.Properties, SimplePolymerItem> function) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(VEx.MOD_ID, name),
                function.apply(new SimplePolymerItem.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(VEx.MOD_ID, name)))));
    }



    public static void registerModItems() {
        VEx.LOGGER.info("Registering ModItems");
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(FLUORITE);
        });
    }
}

// Temporary Disable

package me.fukudck.vex.datagen;

import com.google.common.hash.HashCode;
import eu.pb4.polymer.resourcepack.api.AssetPaths;
import eu.pb4.polymer.resourcepack.extras.api.format.item.ItemAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.item.model.BasicItemModel;
import me.fukudck.vex.registries.VExBlocks;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class VExAssetProvider implements DataProvider {

    private final PackOutput output;

    public VExAssetProvider(FabricPackOutput output) {
        this.output = output;
    }

    public static void runWriters(BiConsumer<String, byte[]> assetWriter) {

        // MultiBlock → trỏ vào item model riêng (có display transform)
        registerItemModel(assetWriter, BuiltInRegistries.ITEM.getKey(VExBlocks.ANDESITE_WAYSTONE.asItem()));

    }

    // Block item thông thường → dùng block model
    private static void registerBlockItem(BiConsumer<String, byte[]> writer, Identifier id) {
        var asset = new ItemAsset(
                new BasicItemModel(id.withPrefix("block/")),
                ItemAsset.Properties.DEFAULT
        );
        writer.accept(AssetPaths.itemAsset(id), asset.toJson().getBytes(StandardCharsets.UTF_8));
    }

    // MultiBlock hoặc block có item model riêng → dùng item model
    private static void registerItemModel(BiConsumer<String, byte[]> writer, Identifier id) {
        var asset = new ItemAsset(
                new BasicItemModel(id.withPrefix("item/")),
                ItemAsset.Properties.DEFAULT
        );
        writer.accept(AssetPaths.itemAsset(id), asset.toJson().getBytes(StandardCharsets.UTF_8));
    }

    // Flat item (SimplePolymerItem)
    private static void registerFlatItem(BiConsumer<String, byte[]> writer, Identifier id) {
        var asset = new ItemAsset(
                new BasicItemModel(id.withPrefix("item/")),
                ItemAsset.Properties.DEFAULT
        );
        writer.accept(AssetPaths.itemAsset(id), asset.toJson().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public CompletableFuture<?> run(CachedOutput writer) {
        BiConsumer<String, byte[]> assetWriter = (path, data) -> {
            try {
                writer.writeIfNeeded(
                        this.output.getOutputFolder().resolve(path),
                        data,
                        HashCode.fromBytes(data)
                );
            } catch (IOException e) {
                e.printStackTrace();
            }
        };
        return CompletableFuture.runAsync(() -> runWriters(assetWriter), Util.backgroundExecutor());
    }

    @Override
    public String getName() {
        return "vex:assets";
    }
}
package me.fukudck.vex;

import me.fukudck.vex.datagen.ModBlockLootTableProvider;
import me.fukudck.vex.datagen.ModBlockTagsProvider;
import me.fukudck.vex.datagen.VExModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class VExDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		var pack = fabricDataGenerator.createPack();

		pack.addProvider(VExModelProvider::new);
		pack.addProvider(ModBlockLootTableProvider::new);
		pack.addProvider(ModBlockTagsProvider::new);
	}
}

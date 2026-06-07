package me.fukudck.vex;

import me.fukudck.vex.datagen.VExLootTableProvider;
import me.fukudck.vex.datagen.VExRecipeProvider;
import me.fukudck.vex.datagen.VExTagsProvider;
import me.fukudck.vex.datagen.VExModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class VExDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		var pack = fabricDataGenerator.createPack();

		pack.addProvider(VExModelProvider::new);
		pack.addProvider(VExLootTableProvider::new);
		pack.addProvider(VExTagsProvider::new);
		pack.addProvider(VExRecipeProvider::new);
	}
}

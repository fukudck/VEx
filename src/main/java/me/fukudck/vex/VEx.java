package me.fukudck.vex;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.resourcepack.extras.api.ResourcePackExtras;
import me.fukudck.vex.command.VExCommands;
import me.fukudck.vex.deformation.DeformationRuntime;
import me.fukudck.vex.events.VExLootTableEvents;
import me.fukudck.vex.registries.VExBlockEntities;
import me.fukudck.vex.registries.VExBlocks;
import me.fukudck.vex.registries.VExEntities;
import me.fukudck.vex.registries.VExCreativeModeTabs;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VEx implements ModInitializer {
	public static final String MOD_ID = "vex";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Hello Fabric world!");
		PolymerResourcePackUtils.addModAssets(MOD_ID);

		ResourcePackExtras.forDefault().addBridgedModelsFolder(
				Identifier.fromNamespaceAndPath(MOD_ID, "block"),
				Identifier.fromNamespaceAndPath(MOD_ID, "particle"),
				Identifier.fromNamespaceAndPath(MOD_ID, "entity")
		);
		ResourcePackExtras.forDefault().addBridgedModelsFolder(
				Identifier.fromNamespaceAndPath(MOD_ID, "item")
		);
		VExBlocks.init();
		VExBlockEntities.init();
		VExItems.init();
		VExEntities.init();

		VExCreativeModeTabs.register();
		VExLootTableEvents.register();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			VExCommands.register(dispatcher);
		});


	}
}
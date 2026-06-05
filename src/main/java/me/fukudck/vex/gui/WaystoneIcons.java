package me.fukudck.vex.gui;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

public class WaystoneIcons {
    public static final List<Item> PRESET = List.of(
            // Row 1 — Precious / Magic
            Items.PLAYER_HEAD,       // Default: shows owner's face
            Items.NETHER_STAR,
            Items.DIAMOND,
            Items.EMERALD,
            Items.AMETHYST_SHARD,
            Items.ECHO_SHARD,
            Items.HEART_OF_THE_SEA,
            Items.ENDER_EYE,
            Items.BLAZE_ROD,

            // Row 2 — Light / Utility
            Items.BEACON,
            Items.CONDUIT,
            Items.LANTERN,
            Items.SOUL_LANTERN,
            Items.SEA_LANTERN,
            Items.GLOWSTONE,
            Items.TORCH,
            Items.CAMPFIRE,
            Items.CRYING_OBSIDIAN,

            // Row 3 — Terrain / Biome
            Items.GRASS_BLOCK,
            Items.OAK_SAPLING,
            Items.SAND,
            Items.ICE,
            Items.NETHERRACK,
            Items.MAGMA_BLOCK,
            Items.END_STONE,
            Items.SCULK,
            Items.MOSS_BLOCK
    );
}

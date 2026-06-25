package me.fukudck.vex.deformation;

import me.fukudck.vex.VEx;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class DeformationIds {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            Identifier.fromNamespaceAndPath(VEx.MOD_ID, "deformation")
    );

    private DeformationIds() {
    }
}
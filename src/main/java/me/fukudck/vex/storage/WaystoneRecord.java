package me.fukudck.vex.storage;


import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.fukudck.vex.util.HashUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.UUID;

public final class WaystoneRecord {
    private UUID owner;
    private String ownerName;
    private String waystoneName;
    private final BlockPos pos;
    private final ResourceKey<Level> world;
    private Item icon;

    public static final Codec<WaystoneRecord> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    UUIDUtil.AUTHLIB_CODEC.fieldOf("waystone_owner").forGetter(WaystoneRecord::getOwnerUUID),
                    Codec.STRING.fieldOf("waystone_owner_name").forGetter(WaystoneRecord::getOwnerName),
                    Codec.STRING.fieldOf("waystone_name").forGetter(WaystoneRecord::getWaystoneName),
                    BlockPos.CODEC.fieldOf("position").forGetter(WaystoneRecord::getPos),
                    Level.RESOURCE_KEY_CODEC.fieldOf("world").forGetter(WaystoneRecord::getWorldKey),
                    BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("icon", Items.PLAYER_HEAD)
                            .forGetter(WaystoneRecord::getIcon))
            .apply(instance, WaystoneRecord::new));

    public WaystoneRecord(UUID owner, String ownerName, String waystoneName, BlockPos pos, ResourceKey<Level> world,
                           Item icon) {
        this.owner = owner;
        this.ownerName = ownerName;
        this.setWaystoneName(waystoneName); // Limits waystone name
        this.pos = pos.immutable();
        this.world = world;
        this.icon = icon == null ? Items.PLAYER_HEAD : icon;
    }

    public UUID getOwnerUUID() {
        return owner;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getWaystoneName() {
        return waystoneName;
    }

    public void setWaystoneName(String waystoneName) {
        waystoneName = waystoneName.substring(0, Math.min(waystoneName.length(), 32));
        this.waystoneName = waystoneName;
    }

    public BlockPos getPos() {
        return pos;
    }

    public ResourceKey<Level> getWorldKey() {
        return world;
    }

    public Item getIcon() {
        return icon;
    }

    public void setIcon(Item icon) {
        this.icon = icon;
    }

    public String getHash() {
        return HashUtil.getHash(this);
    }
}

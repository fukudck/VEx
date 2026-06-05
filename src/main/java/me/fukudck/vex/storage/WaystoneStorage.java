package me.fukudck.vex.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.fukudck.vex.VEx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class WaystoneStorage extends SavedData {
    public HashMap<String, WaystoneRecord> waystones;
    public HashMap<UUID, PlayerData> players;

    public WaystoneStorage() {
        this(new HashMap<>(), new HashMap<>());
    }

    public WaystoneStorage(Map<String, WaystoneRecord> waystones, Map<UUID, PlayerData> players) {
        this.waystones = new HashMap<>(waystones);
        this.players = new HashMap<>(players);
    }

    public static final Codec<WaystoneStorage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.unboundedMap(Codec.STRING, WaystoneRecord.CODEC).fieldOf("waystones")
                            .forGetter(WaystoneStorage::getWaystones),
                    Codec.unboundedMap(UUIDUtil.AUTHLIB_CODEC, PlayerData.CODEC).fieldOf("players")
                            .forGetter(WaystoneStorage::getPlayers))
            .apply(instance, WaystoneStorage::new));

    private static final SavedDataType<WaystoneStorage> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(VEx.MOD_ID, "waystones"),
            WaystoneStorage::new, CODEC, null);

    public Map<String, WaystoneRecord> getWaystones() {
        return waystones;
    }

    public Map<UUID, PlayerData> getPlayers() {
        return players;
    }

    public static WaystoneStorage getServerState(MinecraftServer server) {
        SavedDataStorage persistentStateManager = server.getDataStorage();
        WaystoneStorage state = persistentStateManager.computeIfAbsent(TYPE);

        state.setDirty();

        return state;
    }

    // Create a waystone
    public WaystoneRecord createWaystone(BlockPos pos, Level world, Player player) {
        WaystoneRecord record = new WaystoneRecord(player.getUUID(), player.getName().getString(),
                "Test Waystone", pos, world.dimension(), Items.PLAYER_HEAD);
        String hash = record.getHash();
        this.waystones.put(hash, record);

        getPlayerState(player).discoveredWaystones.add(hash);

        return record;
    }

    public static PlayerData getPlayerState(Player player) {
        WaystoneStorage serverState = getServerState(Objects.requireNonNull(player.level().getServer()));

        return serverState.players.computeIfAbsent(player.getUUID(), uuid -> new PlayerData());
    }

    public void amnesiaWaystone(WaystoneRecord record) {
        String hash = record.getHash();

        for (PlayerData playerData : this.players.values()) {
            playerData.discoveredWaystones.remove(hash);
        }
    }

    // Remove all traces of waystone
    public void destroyWaystone(WaystoneRecord record) {

        VEx.LOGGER.info("[VEx] destroyWaystone: {}", record.getHash());
        amnesiaWaystone(record);

        this.waystones.remove(record.getHash());

    }

    public WaystoneRecord getWaystone(String hash) {
        return this.waystones.get(hash);
    }

    public WaystoneRecord getWaystoneByPrefix(String prefix) {
        return this.waystones.entrySet().stream()
                .filter(e -> e.getKey().startsWith(prefix))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }




}

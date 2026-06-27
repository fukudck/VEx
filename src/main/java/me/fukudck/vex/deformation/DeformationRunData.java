package me.fukudck.vex.deformation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.fukudck.vex.VEx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeformationRunData extends SavedData {
    private final HashMap<UUID, RunRecord> runs;
    private int nextRunIndex;

    public DeformationRunData() {
        this(new HashMap<>(), 0);
    }

    public DeformationRunData(Map<UUID, RunRecord> runs, int nextRunIndex) {
        this.runs = new HashMap<>(runs);
        this.nextRunIndex = nextRunIndex;
    }

    public static final Codec<DeformationRunData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.unboundedMap(UUIDUtil.AUTHLIB_CODEC, RunRecord.CODEC).fieldOf("runs")
                            .forGetter(DeformationRunData::getRuns),
                    Codec.INT.optionalFieldOf("next_run_index", 0).forGetter(DeformationRunData::getNextRunIndex))
            .apply(instance, DeformationRunData::new));

    private static final SavedDataType<DeformationRunData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(VEx.MOD_ID, "deformation_runs"), DeformationRunData::new, CODEC, null);

    public static DeformationRunData get(MinecraftServer server) {
        SavedDataStorage storage = server.getDataStorage();
        DeformationRunData state = storage.computeIfAbsent(TYPE);
        state.setDirty();
        return state;
    }

    public RunRecord getOrCreateRun(ServerPlayer player, BlockPos entrancePos) {
        RunRecord existing = this.runs.get(player.getUUID());
        if (existing != null && existing.dungeonOrigin().getY() > 48) {
            this.runs.remove(player.getUUID());
            existing = null;
        }
        if (existing != null) {
            return existing;
        }

        int index = this.nextRunIndex++;
        int gridX = index % 128;
        int gridZ = index / 128;
        BlockPos origin = new BlockPos((gridX * 1024) - 32768, 8, (gridZ * 1024) - 32768);
        RunRecord run = new RunRecord(origin, entrancePos.immutable(), false, 1 + player.getRandom().nextInt(9));
        this.runs.put(player.getUUID(), run);
        this.setDirty();
        return run;
    }

    public RunRecord getRun(ServerPlayer player) {
        return this.runs.get(player.getUUID());
    }

    public void markGenerated(ServerPlayer player) {
        RunRecord run = this.runs.get(player.getUUID());
        if (run != null) {
            this.runs.put(player.getUUID(), run.withGenerated(true));
            this.setDirty();
        }
    }

    public void clearRun(ServerPlayer player) {
        this.runs.remove(player.getUUID());
        this.setDirty();
    }

    public Map<UUID, RunRecord> getRuns() {
        return this.runs;
    }

    public int getNextRunIndex() {
        return this.nextRunIndex;
    }

    public record RunRecord(BlockPos dungeonOrigin, BlockPos entrancePos, boolean generated, int startingRoom) {
        public static final Codec<RunRecord> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        BlockPos.CODEC.fieldOf("dungeon_origin").forGetter(RunRecord::dungeonOrigin),
                        BlockPos.CODEC.fieldOf("entrance_pos").forGetter(RunRecord::entrancePos),
                        Codec.BOOL.optionalFieldOf("generated", false).forGetter(RunRecord::generated),
                        Codec.INT.optionalFieldOf("starting_room", 1).forGetter(RunRecord::startingRoom))
                .apply(instance, RunRecord::new));

        public RunRecord withGenerated(boolean generated) {
            return new RunRecord(this.dungeonOrigin, this.entrancePos, generated, this.startingRoom);
        }
    }
}
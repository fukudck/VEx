package me.fukudck.vex.storage;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.fukudck.vex.util.WaystoneHashUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class WaystoneRecord {
    private UUID owner;
    private String ownerName;
    private String waystoneName;
    private final BlockPos pos;
    private final ResourceKey<Level> world;
    private final AccessSettings accessSettings;
    private Item icon;

    public static final Codec<WaystoneRecord> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    UUIDUtil.AUTHLIB_CODEC.fieldOf("waystone_owner").forGetter(WaystoneRecord::getOwnerUUID),
                    Codec.STRING.fieldOf("waystone_owner_name").forGetter(WaystoneRecord::getOwnerName),
                    Codec.STRING.fieldOf("waystone_name").forGetter(WaystoneRecord::getWaystoneName),
                    BlockPos.CODEC.fieldOf("position").forGetter(WaystoneRecord::getPos),
                    Level.RESOURCE_KEY_CODEC.fieldOf("world").forGetter(WaystoneRecord::getWorldKey),
                    AccessSettings.CODEC.optionalFieldOf("waystone_mode", new AccessSettings(AccessSettings.Mode.DISCOVERY))
                            .forGetter(WaystoneRecord::getAccessSettings),
                    BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("icon", Items.PLAYER_HEAD)
                            .forGetter(WaystoneRecord::getIcon))
            .apply(instance, WaystoneRecord::new));

    public WaystoneRecord(UUID owner, String ownerName, String waystoneName, BlockPos pos, ResourceKey<Level> world,
            AccessSettings accessSettings, Item icon) {
        this.owner = owner;
        this.ownerName = ownerName;
        this.setWaystoneName(waystoneName);
        this.pos = pos.immutable();
        this.world = world;
        this.accessSettings = accessSettings;
        this.icon = icon == null ? Items.PLAYER_HEAD : icon;
    }

    public void handleTeleport(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        assert server != null;

        if (!server.isSameThread()) {
            server.execute(() -> handleTeleport(player));
            return;
        }

        int requiredXp = getXpCost(player);
        if (requiredXp > 0) {
            if (player.experienceLevel < requiredXp) {
                player.sendOverlayMessage(Component
                        .translatable("error.vex.waystone.not_enough_xp", requiredXp - player.experienceLevel)
                        .withStyle(ChatFormatting.RED));
                return;
            }
            player.giveExperienceLevels(-requiredXp);
        }

        ServerLevel targetWorld = server.getLevel(this.world);
        if (targetWorld == null) {
            player.sendSystemMessage(
                    Component.translatable("error.vex.waystone.no_dimension").withStyle(ChatFormatting.RED));
            return;
        }

        BlockPos landingPos = findSafeLanding(targetWorld);
        Vec3 center = landingPos.getBottomCenter();
        player.teleportTo(targetWorld, center.x(), center.y(), center.z(), Set.of(), player.getYRot(),
                player.getXRot(), false);
        targetWorld.playSound(null, landingPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
        targetWorld.sendParticles(ParticleTypes.PORTAL, center.x(), center.y() + 1f, center.z(), 16, 0.5d, 0.5d,
                0.5d, 0.1d);
    }

    private BlockPos findSafeLanding(ServerLevel world) {
        List<Vec3i> checks = List.of(
                new Vec3i(-1, -1, 0), new Vec3i(1, -1, 0), new Vec3i(0, -1, -1),
                new Vec3i(0, -1, 1), new Vec3i(-1, -1, -1), new Vec3i(1, -1, 1),
                new Vec3i(1, -1, -1), new Vec3i(-1, -1, 1));

        for (Vec3i offset : checks) {
            BlockPos ground = this.pos.offset(offset);
            BlockPos feet = ground.above();
            BlockPos head = feet.above();

            if (!world.getBlockState(ground).getCollisionShape(world, ground).isEmpty()
                    && world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()
                    && world.getBlockState(head).getCollisionShape(world, head).isEmpty()) {
                return feet;
            }
        }

        // Fallback: above the waystone (waystone blocks are passable barriers)
        return this.pos.above().above();
    }

    public boolean canPlayerEdit(ServerPlayer player) {
        return this.owner.equals(player.getUUID())
                || Objects.requireNonNull(player.level().getServer()).getPlayerList()
                        .isOp(new NameAndId(player.getGameProfile()));
    }

    public int getXpCost(ServerPlayer player) {
        return 0;
    }

    public ItemStack getIconOrHead(@Nullable MinecraftServer server) {
        if (icon != null && icon != Items.PLAYER_HEAD)
            return icon.getDefaultInstance();

        GameProfile profile = new GameProfile(this.owner, this.ownerName);
        if (server != null) {
            MinecraftSessionService service = server.services().sessionService();
            if (service.getTextures(profile) == MinecraftProfileTextures.EMPTY) {
                ProfileResult fetched = service.fetchProfile(profile.id(), false);
                if (fetched != null)
                    profile = fetched.profile();
            }
        }

        ItemStack head = Items.PLAYER_HEAD.getDefaultInstance();
        head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
        return head;
    }

    public UUID getOwnerUUID() {
        return owner;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwner(Player player) {
        this.owner = player.getUUID();
        this.ownerName = player.getGameProfile().name();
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

    public AccessSettings getAccessSettings() {
        return accessSettings;
    }

    public Item getIcon() {
        return icon;
    }

    public void setIcon(Item icon) {
        this.icon = icon;
    }

    public String asString() {
        return WaystoneHashUtil.waystoneIdentifier(pos, world);
    }

    public String getHash() {
        return WaystoneHashUtil.getHash(this);
    }

    public Component getWaystoneText() {
        return Component.literal(this.waystoneName);
    }

    public ServerLevel getWorld(MinecraftServer server) {
        return server.getLevel(this.world);
    }

    public static class AccessSettings {
        public enum Mode { PRIVATE, DISCOVERY, PUBLIC }

        private Mode mode;
        private boolean protection; // true = only owner/op can break; false = anyone can break

        public static final Codec<AccessSettings> CODEC = RecordCodecBuilder.create(instance -> instance
                .group(
                        Codec.STRING.xmap(
                                s -> { try { return Mode.valueOf(s); } catch (Exception e) { return Mode.DISCOVERY; } },
                                Enum::name)
                                .optionalFieldOf("mode", Mode.DISCOVERY).forGetter(as -> as.mode),
                        Codec.BOOL.optionalFieldOf("protection", true).forGetter(as -> as.protection))
                .apply(instance, AccessSettings::new));

        public AccessSettings() {
            this(Mode.DISCOVERY, true);
        }

        public AccessSettings(Mode mode) {
            this(mode, true);
        }

        public AccessSettings(Mode mode, boolean protection) {
            this.mode = mode;
            this.protection = protection;
        }

        public void cycleMode() {
            Mode[] modes = Mode.values();
            this.mode = modes[(this.mode.ordinal() + 1) % modes.length];
        }

        public void toggleProtection() {
            this.protection = !this.protection;
        }

        public boolean canPlayerAccess(WaystoneRecord parent, ServerPlayer player) {
            return switch (mode) {
                case PRIVATE -> parent.owner.equals(player.getUUID());
                case DISCOVERY -> parent.owner.equals(player.getUUID())
                        || WaystoneStorage.getPlayerState(player).discoveredWaystones.contains(parent.getHash());
                case PUBLIC -> true;
            };
        }

        public Mode getMode() { return mode; }
        public void setMode(Mode mode) { this.mode = mode; }
        public boolean isProtected() { return protection; }
        public void setProtected(boolean protection) { this.protection = protection; }
    }
}

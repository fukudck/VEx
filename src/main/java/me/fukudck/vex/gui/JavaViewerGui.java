package me.fukudck.vex.gui;

import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.AnvilInputGui;
import eu.pb4.sgui.api.gui.SimpleGui;
import me.fukudck.vex.storage.PlayerData;
import me.fukudck.vex.storage.WaystoneRecord;
import me.fukudck.vex.storage.WaystoneStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class JavaViewerGui extends SimpleGui {
    private static final int ITEMS_PER_PAGE = 9 * 5;
    private final WaystoneRecord waystone;
    private int pageIndex = 0;

    private final List<WaystoneRecord> accessible;
    private final int maxPages;

    public JavaViewerGui(ServerPlayer player, @Nullable WaystoneRecord waystone) {
        super(MenuType.GENERIC_9x6, player, false);
        this.waystone = waystone;

        WaystoneStorage storage = WaystoneStorage.getServerState(player.level().getServer());
        this.accessible = storage.getAccessibleWaystones(player, waystone);
        this.maxPages = Math.max(Math.ceilDiv(this.accessible.size(), ITEMS_PER_PAGE), 1);

        this.updateMenu();
    }

    public void updateMenu() {
        if (waystone != null) {
            this.setTitle(Component.literal(String.format("%s [%s] (%s/%s)",
                    waystone.getWaystoneName(), waystone.getOwnerName(), pageIndex + 1, maxPages)));
        } else {
            this.setTitle(Component.literal(String.format("Waystones (%s/%s)", pageIndex + 1, maxPages)));
        }

        int offset = ITEMS_PER_PAGE * pageIndex;

        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            this.clearSlot(i);
        }

        for (int i = offset; i < this.accessible.size(); i++) {
            WaystoneRecord record = this.accessible.get(i);
            int slot = i - offset;
            if (slot >= 45) break;

            WaystoneRecord.AccessSettings.Mode mode = record.getAccessSettings().getMode();
            BlockPos pos = record.getPos();

            GuiElementBuilder element = new GuiElementBuilder(record.getIconOrHead(player.level().getServer()))
                    .setName(record.getWaystoneText().copy().withStyle(ChatFormatting.YELLOW))
                    .setLore(List.of(
                            Component.literal("At [" +pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "] in " + record.getWorldKey().identifier()).withStyle(ChatFormatting.GRAY),
                            Component.literal("◆ ").withStyle(getModeColor(mode))
                                    .append(Component.translatable(getModeKey(mode)).withStyle(getModeColor(mode))),
                                Component.literal("Owner: " + record.getOwnerName())
                                    .withStyle(ChatFormatting.GRAY)));

            if (mode == WaystoneRecord.AccessSettings.Mode.PUBLIC)
                element.glow(true);

            element.setCallback((index, type, action, gui) -> {
                if (type.isRight) {
                    WaystoneStorage storage = WaystoneStorage.getServerState(player.level().getServer());
                    if (mode == WaystoneRecord.AccessSettings.Mode.DISCOVERY
                            && !record.getOwnerUUID().equals(player.getUUID())
                            && storage.waystones.containsKey(record.getHash()))
                        new ConfirmDeleteGui(waystone, record, player).open();
                } else {
                    record.handleTeleport(player);
                    gui.close();
                }
            });

            this.setSlot(slot, element);
        }

        for (int i = 45; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder(Items.GRAY_STAINED_GLASS_PANE).setName(Component.empty()));
        }

        this.setSlot(45, new GuiElementBuilder(Items.PLAYER_HEAD)
                .setProfileSkinTexture(IconConstants.ARROW_LEFT)
                .setName(Component.translatable("gui.vex.waystone.page_previous"))
                .setCallback((index, type, action, gui) -> previousPage()));

        this.setSlot(47, new GuiElementBuilder(Items.PLAYER_HEAD)
                .setProfileSkinTexture(IconConstants.ARROW_RIGHT)
                .setName(Component.translatable("gui.vex.waystone.page_next"))
                .setCallback((index, type, action, gui) -> nextPage()));

        if (waystone == null) return;

        if (waystone.canPlayerEdit(player)) {
            // Protection toggle (slot 49)
            boolean prot = waystone.getAccessSettings().isProtected();
            this.setSlot(49, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.SHIELD)
                    .setName(Component.translatable(
                            prot ? "gui.vex.waystone.protection_on" : "gui.vex.waystone.protection_off")
                            .withStyle(prot ? ChatFormatting.GREEN : ChatFormatting.RED))
                    .setLore(List.of(Component.translatable("gui.vex.waystone.protection_hint")
                            .withStyle(ChatFormatting.GRAY)))
                    .setCallback((index, type, action, gui) -> {
                        waystone.getAccessSettings().toggleProtection();
                        this.updateMenu();
                    }));

            if (Objects.requireNonNull(player.level().getServer()).getPlayerList()
                    .isOp(new NameAndId(player.getGameProfile()))
                    && !waystone.getOwnerUUID().equals(player.getUUID())) {
                this.setSlot(50, new GuiElementBuilder(Items.PLAYER_HEAD)
                        .setProfileSkinTexture(IconConstants.CHEST)
                        .setName(Component.translatable("gui.vex.waystone.steal_waystone").withStyle(ChatFormatting.RED))
                        .setCallback((index, type, action, gui) -> {
                            waystone.setOwner(player);
                            this.updateMenu();
                        }));
            }

            this.setSlot(51, new GuiElementBuilder(waystone.getIconOrHead(player.level().getServer()))
                    .setName(Component.translatable("gui.vex.waystone.change_icon").withStyle(ChatFormatting.YELLOW))
                    .glow()
                    .setCallback((index, type, action, gui) -> new IconGui(waystone, player).open()));

            this.setSlot(52, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.ANVIL)
                    .setName(Component.translatable("gui.vex.waystone.change_name").withStyle(ChatFormatting.YELLOW))
                    .setCallback((index, type, action, gui) -> new NameGui(waystone, player).open()));

            WaystoneRecord.AccessSettings.Mode currentMode = waystone.getAccessSettings().getMode();
            this.setSlot(53, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(getModeIcon(currentMode))
                    .setName(Component.translatable(getModeKey(currentMode)).withStyle(getModeColor(currentMode)))
                    .setLore(List.of(Component.translatable("gui.vex.waystone.mode_hint").withStyle(ChatFormatting.GRAY)))
                    .setCallback((index, type, action, gui) -> {
                        waystone.getAccessSettings().cycleMode();
                        this.updateMenu();
                    }));
        }
    }

    public void previousPage() {
        pageIndex--;
        if (pageIndex < 0) pageIndex = maxPages - 1;
        this.updateMenu();
    }

    public void nextPage() {
        pageIndex++;
        if (pageIndex >= maxPages) pageIndex = 0;
        this.updateMenu();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private static ChatFormatting getModeColor(WaystoneRecord.AccessSettings.Mode mode) {
        return switch (mode) {
            case PRIVATE -> ChatFormatting.RED;
            case DISCOVERY -> ChatFormatting.YELLOW;
            case PUBLIC -> ChatFormatting.GREEN;
        };
    }

    private static String getModeKey(WaystoneRecord.AccessSettings.Mode mode) {
        return switch (mode) {
            case PRIVATE -> "gui.vex.waystone.mode_private";
            case DISCOVERY -> "gui.vex.waystone.mode_discovery";
            case PUBLIC -> "gui.vex.waystone.mode_public";
        };
    }

    private static String getModeIcon(WaystoneRecord.AccessSettings.Mode mode) {
        return switch (mode) {
            case PRIVATE -> IconConstants.SHIELD;
            case DISCOVERY -> IconConstants.OBSERVER;
            case PUBLIC -> IconConstants.GLOBE;
        };
    }

    private static String getDimensionName(ResourceKey<Level> dimension) {
        String full = dimension.identifier().toString(); // e.g. "minecraft:overworld"
        String path = full.contains(":") ? full.substring(full.indexOf(':') + 1) : full;
        return switch (path) {
            case "overworld" -> "Overworld";
            case "the_nether" -> "The Nether";
            case "the_end" -> "The End";
            default -> {
                String last = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1) : path;
                yield last.substring(0, 1).toUpperCase() + last.substring(1).replace("_", " ");
            }
        };
    }

    // ── Sub-GUIs ─────────────────────────────────────────────────────────────

    protected static class NameGui extends AnvilInputGui {
        private final WaystoneRecord waystone;

        public NameGui(WaystoneRecord waystone, ServerPlayer player) {
            super(player, false);
            this.waystone = waystone;

            this.setDefaultInputValue(waystone.getWaystoneName());
            this.setSlot(1, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.CANCEL)
                    .setName(Component.translatable("gui.back"))
                    .setCallback((index, type, action, gui) -> gui.close()));
            this.setSlot(2, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.CHECKMARK)
                    .setName(CommonComponents.GUI_DONE)
                    .setCallback((index, type, action, gui) -> {
                        waystone.setWaystoneName(this.getInput());
                        gui.close();
                    }));
            this.setTitle(Component.translatable("gui.vex.waystone.change_name_title"));
        }

        @Override
        public void close() {
            super.close();
            ViewerUtil.openJavaGui(player, waystone);
        }
    }

    protected static class IconGui extends SimpleGui {
        private static final int ICON_SLOTS = 27; // 3 rows × 9
        private final WaystoneRecord waystone;

        public IconGui(WaystoneRecord waystone, ServerPlayer player) {
            super(MenuType.GENERIC_9x4, player, false);
            this.waystone = waystone;
            this.setTitle(Component.translatable("gui.vex.waystone.change_icon_title"));
            this.updateMenu();
        }

        private void updateMenu() {
            // Fill all slots with glass first
            for (int i = 0; i < 36; i++) {
                this.setSlot(i, new GuiElementBuilder(Items.GRAY_STAINED_GLASS_PANE)
                        .setName(Component.empty()));
            }

            // Back button in center of bottom row (slot 31)
            this.setSlot(31, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.ARROW_LEFT)
                    .setName(CommonComponents.GUI_BACK.copy().withStyle(ChatFormatting.YELLOW))
                    .setCallback((index, type, action, gui) -> gui.close()));

            // Preset icons in the first 27 slots
            for (int i = 0; i < Math.min(ICON_SLOTS, WaystoneIcons.PRESET.size()); i++) {
                final Item iconItem = WaystoneIcons.PRESET.get(i);

                // For PLAYER_HEAD, preview the owner's head; otherwise default instance
                ItemStack preview = (iconItem == Items.PLAYER_HEAD)
                        ? waystone.getIconOrHead(player.level().getServer())
                        : new GuiElementBuilder(iconItem).asStack();

                boolean isSelected = (iconItem == waystone.getIcon());

                GuiElementBuilder btn = new GuiElementBuilder(preview)
                        .setName(Component.translatable(iconItem.getDescriptionId())
                                .withStyle(isSelected ? ChatFormatting.GREEN : ChatFormatting.WHITE))
                        .setCallback((index, type, action, gui) -> {
                            waystone.setIcon(iconItem);
                            gui.close();
                        });

                if (isSelected) btn.glow(true);

                this.setSlot(i, btn);
            }
        }

        @Override
        public void close() {
            super.close();
            ViewerUtil.openJavaGui(player, waystone);
        }
    }

    protected static class ConfirmDeleteGui extends SimpleGui {
        private final WaystoneRecord waystone;
        private final WaystoneRecord target;

        public ConfirmDeleteGui(WaystoneRecord waystone, WaystoneRecord target, ServerPlayer player) {
            super(MenuType.GENERIC_9x3, player, false);
            this.waystone = waystone;
            this.target = target;
            this.setTitle(Component.translatable("gui.vex.waystone.forget_waystone", target.getWaystoneName()));
            this.updateMenu();
        }

        private void updateMenu() {
            for (int i = 0; i < (9 * 3); i++) {
                this.setSlot(i, new GuiElementBuilder(Items.GRAY_STAINED_GLASS_PANE).setName(Component.empty()));
            }

            this.setSlot(10, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.TRASH)
                    .setName(Component.translatable("selectWorld.deleteButton").withStyle(ChatFormatting.RED))
                    .setCallback((index, type, action, gui) -> {
                        PlayerData data = WaystoneStorage.getPlayerState(player);
                        data.getDiscoveredWaystones().remove(this.target.getHash());
                        gui.close();
                    }));

            this.setSlot(16, new GuiElementBuilder(Items.PLAYER_HEAD)
                    .setProfileSkinTexture(IconConstants.ARROW_LEFT)
                    .setName(CommonComponents.GUI_CANCEL.copy().withStyle(ChatFormatting.GREEN))
                    .setCallback((index, type, action, gui) -> gui.close()));
        }

        @Override
        public void close() {
            super.close();
            ViewerUtil.openJavaGui(player, waystone);
        }
    }
}

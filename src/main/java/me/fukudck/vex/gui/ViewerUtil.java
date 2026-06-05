package me.fukudck.vex.gui;

import me.fukudck.vex.storage.WaystoneRecord;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.UUID;

public class ViewerUtil {
    public static HashSet<UUID> mayAccessAll = new HashSet<>();

    public static void openGui(ServerPlayer player, @Nullable WaystoneRecord record) {
        openJavaGui(player, record);
    }

    public static void openJavaGui(ServerPlayer player, @Nullable WaystoneRecord record) {
        JavaViewerGui gui = new JavaViewerGui(player, record);
        gui.open();
    }
}

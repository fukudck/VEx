package me.fukudck.vex.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.arguments.StringArgumentType;
import me.fukudck.vex.VEx;
import me.fukudck.vex.storage.WaystoneRecord;
import me.fukudck.vex.storage.WaystoneStorage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

public class VExCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("vex")
                        .then(Commands.literal("debug")
                                .then(Commands.literal("waystones")
                                        .executes(ctx -> {
                                            MinecraftServer server = ctx.getSource().getServer();
                                            WaystoneStorage storage = WaystoneStorage.getServerState(server);

                                            if (storage.waystones.isEmpty()) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("No waystones found!"), false);
                                                return 0;
                                            }

                                            storage.waystones.forEach((hash, record) -> {
                                                ctx.getSource().sendSuccess(() -> Component.literal(
                                                        "§6[Waystone]§r " + record.getWaystoneName() +
                                                                " | Owner: " + record.getOwnerName() +
                                                                " | Pos: " + record.getPos() +
                                                                " | Hash: " + hash.substring(0, 8) + "..."
                                                ), false);
                                            });

                                            return storage.waystones.size();
                                        })
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.literal("waystone")
                                        .then(Commands.argument("hash", StringArgumentType.string())
                                                .suggests((ctx, builder) -> {
                                                    WaystoneStorage storage = WaystoneStorage.getServerState(ctx.getSource().getServer());
                                                    storage.waystones.forEach((hash, record) ->
                                                            builder.suggest(hash,
                                                                    () -> record.getWaystoneName() + " | " + record.getOwnerName())
                                                    );
                                                    return builder.buildFuture();
                                                })
                                                .executes(ctx -> {
                                                    String input = StringArgumentType.getString(ctx, "hash");
                                                    MinecraftServer server = ctx.getSource().getServer();
                                                    WaystoneStorage storage = WaystoneStorage.getServerState(server);

                                                    WaystoneRecord found = storage.getWaystone(input);

                                                    if (found == null) {
                                                        ctx.getSource().sendFailure(Component.literal("Waystone not found: " + input));
                                                        return 0;
                                                    }

                                                    storage.destroyWaystone(found);
                                                    storage.setDirty();
                                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                                            "§cRemoved §r" + found.getWaystoneName() + " §cat " + found.getPos()
                                                    ), true);
                                                    return 1;
                                                })
                                        )
                                )
                        )
        );
    }
}

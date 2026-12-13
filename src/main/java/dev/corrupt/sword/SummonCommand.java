package dev.corrupt.sword;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class SummonCommand {
    private SummonCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> d) {
        d.register(CommandManager.literal("summoning")
                // OP level 2+ (GAMEMASTERS), enforced server-side by Brigadier
                .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("the_corrupt_sword").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    ServerPlayerEntity player = src.getPlayer();
                    if (player == null) {
                        src.sendError(Text.literal("Run this as a player (the sword binds to its summoner)."));
                        return 0;
                    }
                    if (!SummonManager.start(player)) {
                        src.sendError(Text.literal("A summoning is already in progress."));
                        return 0;
                    }
                    return 1;
                })));
    }
}

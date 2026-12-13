package dev.corrupt.sword;

import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.BannedPlayerList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Date;

public final class BanService {
    private BanService() {}

    public static void ban(ServerPlayerEntity target, ServerPlayerEntity by) {
        MinecraftServer server = target.getEntityWorld().getServer();
        if (server == null) return;
        try {
            BannedPlayerList list = server.getPlayerManager().getUserBanList();
            PlayerConfigEntry entry = target.getPlayerConfigEntry();
            if (list.contains(entry)) return; // already banned -> no duplicate announcement
            // Vanilla ban list: persisted to banned-players.json, enforced on login by vanilla.
            list.add(new BannedPlayerEntry(entry, new Date(), by.getName().getString(), null,
                    "Struck by the Corrupt Sword"));
            String name = target.getName().getString();
            server.getPlayerManager().broadcast(
                    Text.literal("CORRUPT BANNED: ").formatted(Formatting.DARK_PURPLE, Formatting.BOLD)
                            .append(Text.literal(name).formatted(Formatting.RED, Formatting.BOLD)), false);
            CorruptSwordMod.LOGGER.info("{} banned {} with the Corrupt Sword", by.getName().getString(), name);
            target.networkHandler.disconnect(Text.literal("You were struck by the Corrupt Sword.")
                    .formatted(Formatting.DARK_PURPLE));
        } catch (Exception e) {
            CorruptSwordMod.LOGGER.error("Ban failed", e);
        }
    }
}

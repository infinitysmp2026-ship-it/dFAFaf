package dev.corrupt.sword;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CorruptSwordMod implements ModInitializer {
    public static final String MOD_ID = "corruptsword";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> SummonCommand.register(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(SummonManager::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(HitHandler::onDamage);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SummonManager.cancel(handler.getPlayer().getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SummonManager.clear());
        LOGGER.info("Corrupt Sword loaded.");
    }
}

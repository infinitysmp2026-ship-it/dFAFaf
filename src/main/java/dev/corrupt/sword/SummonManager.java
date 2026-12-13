package dev.corrupt.sword;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.*;

/** Server-authoritative 8s summoning. Visuals = vanilla particles/sounds/item_display (no client mod needed). */
public final class SummonManager {
    private static final Map<UUID, Summon> ACTIVE = new HashMap<>();
    private static final int P1 = 40, P2 = 90, P3 = 130, END = 160;
    private static final DustParticleEffect PURPLE = new DustParticleEffect(0x8A2BE2, 1.4f);

    private SummonManager() {}

    public static boolean start(ServerPlayerEntity p) {
        if (ACTIVE.containsKey(p.getUuid())) return false;
        ACTIVE.put(p.getUuid(), new Summon(p));
        return true;
    }

    public static void cancel(UUID id) {
        Summon s = ACTIVE.remove(id);
        if (s != null) s.discard();
    }

    public static void clear() {
        ACTIVE.values().forEach(Summon::discard);
        ACTIVE.clear();
    }

    public static void tick(MinecraftServer server) {
        Iterator<Summon> it = ACTIVE.values().iterator();
        while (it.hasNext()) {
            Summon s = it.next();
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(s.player);
            if (p == null || p.isRemoved() || !p.isAlive()) { s.discard(); it.remove(); continue; }
            try {
                if (s.step(server, p)) it.remove();
            } catch (Exception e) {
                CorruptSwordMod.LOGGER.error("Summon failed", e);
                s.discard();
                it.remove();
            }
        }
    }

    private static final class Summon {
        final UUID player;
        final ServerWorld world;
        final Vec3d base;
        final String tag;
        UUID display;
        int age = 0;
        float yaw = 0;
        Vec3d hover;

        Summon(ServerPlayerEntity p) {
            player = p.getUuid();
            world = (ServerWorld) p.getEntityWorld();
            base = p.getEntityPos().add(Vec3d.fromPolar(0, p.getYaw()).multiply(1.6));
            tag = "cs_" + UUID.randomUUID().toString().substring(0, 8);
        }

        boolean step(MinecraftServer server, ServerPlayerEntity p) {
            int t = age++;
            if (t == 0) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, END + 10, 6, false, false, false));
                world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, SoundCategory.PLAYERS, 1.2f, 0.6f);
                world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_WITHER_AMBIENT, SoundCategory.PLAYERS, 1.0f, 0.5f);
            }
            if (t < P1) { // PHASE 1: corruption activation
                for (int i = 0; i < 4; i++) {
                    double a = t * 0.3 + i * Math.PI / 2;
                    world.spawnParticles(PURPLE, p.getX() + Math.cos(a) * 1.5, p.getY() + 0.1 + t * 0.04, p.getZ() + Math.sin(a) * 1.5, 1, 0, 0, 0, 0);
                }
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6 + t * 0.05;
                    world.spawnParticles(ParticleTypes.LARGE_SMOKE, base.x + Math.cos(a) * 2, base.y + 0.05, base.z + Math.sin(a) * 2, 1, 0, 0.02, 0, 0.01);
                }
            } else if (t < END) {
                if (t == P1) spawnDisplay();
                Vec3d pos;
                if (t < P2) { // PHASE 2: emerge
                    double f = (t - P1) / (double) (P2 - P1);
                    pos = new Vec3d(base.x, base.y - 1.6 + f * 2.1, base.z);
                    yaw += 2;
                    world.spawnParticles(ParticleTypes.LARGE_SMOKE, base.x, base.y + 0.1, base.z, 3, 0.4, 0.05, 0.4, 0.01);
                    world.spawnParticles(ParticleTypes.PORTAL, base.x, pos.y + 1, base.z, 4, 0.3, 0.6, 0.3, 0.2);
                } else if (t < P3) { // PHASE 3: float + rotate
                    double rise = Math.min(1.0, (t - P2) / 20.0) * 0.9;
                    pos = new Vec3d(base.x, base.y + 0.5 + rise + Math.sin((t - P2) * 0.15) * 0.15, base.z);
                    yaw += 6;
                    hover = pos;
                    for (int i = 0; i < 3; i++)
                        world.spawnParticles(PURPLE, pos.x, pos.y + 1, pos.z, 2, 0.25, 0.8, 0.25, 0);
                    world.spawnParticles(ParticleTypes.Witch, pos.x, pos.y + 1, pos.z, 2, 0.2, 0.6, 0.2, 0.01);
                } else { // PHASE 4: fly to hand
                    double f = (t - P3) / (double) (END - P3);
                    f = f * f;
                    Vec3d hand = p.getEntityPos().add(Vec3d.fromPolar(0, p.getYaw()).multiply(0.5)).add(0, 0.6, 0);
                    pos = hover.lerp(hand, f);
                    yaw += 12;
                    world.spawnParticles(PURPLE, pos.x, pos.y + 0.8, pos.z, 4, 0.2, 0.4, 0.2, 0);
                }
                Entity e = display == null ? null : world.getEntity(display);
                if (e != null) { e.setPosition(pos.x, pos.y, pos.z); e.setYaw(yaw); }
            }
            if (t >= END) { // acquisition (once: Summon is removed right after)
                discard();
                var old = p.getMainHandStack();
                p.setStackInHand(Hand.MAIN_HAND, SwordItem.create(p.getUuid()));
                if (!old.isEmpty()) p.getInventory().offerOrDrop(old);
                world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_TRIDENT_RETURN, SoundCategory.PLAYERS, 1.5f, 0.6f);
                world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 0.5f);
                world.spawnParticles(ParticleTypes.Witch, p.getX(), p.getY() + 1, p.getZ(), 40, 0.5, 0.8, 0.5, 0.05);
                p.removeStatusEffect(StatusEffects.SLOWNESS);
                return true;
            }
            return false;
        }

        void spawnDisplay() {
            String dim = world.getRegistryKey().getValue().toString();
            String cmd = String.format(Locale.ROOT,
                    "execute in %s run summon minecraft:item_display %f %f %f {Tags:[\"corrupt_summon\",\"%s\"],teleport_duration:3,item_display:\"fixed\","
                            + "item:{id:\"minecraft:netherite_sword\",count:1,components:{\"minecraft:item_model\":\"corruptsword:corrupt_sword\",\"minecraft:enchantment_glint_override\":true}},"
                            + "transformation:{left_rotation:[0f,0f,0.3827f,0.9239f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[2.5f,2.5f,2.5f]}}",
                    dim, base.x, base.y - 1.6, base.z, tag);
            MinecraftServer server = world.getServer();
try {
    server.getCommandManager().getDispatcher().execute(cmd, server.getCommandSource().withSilent());
} catch (Exception e) {
    CorruptSwordMod.LOGGER.error("Summon command failed", e);
}            List<DisplayEntity.ItemDisplayEntity> found = world.getEntitiesByType(EntityType.ITEM_DISPLAY,
                    new Box(base.x - 3, base.y - 5, base.z - 3, base.x + 3, base.y + 5, base.z + 3),
                    e -> e.getCommandTags().contains(tag));
            if (!found.isEmpty()) display = found.get(0).getUuid();
            else CorruptSwordMod.LOGGER.warn("Summon display entity not found");
        }

        void discard() {
            if (display == null) return;
            Entity e = world.getEntity(display);
            if (e != null) e.discard();
            display = null;
        }
    }
}

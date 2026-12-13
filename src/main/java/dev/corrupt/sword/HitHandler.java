package dev.corrupt.sword;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public final class HitHandler {
    private HitHandler() {}

    /** Returns false to cancel normal damage. Runs server-side only. */
    public static boolean onDamage(LivingEntity entity, DamageSource src, float amount) {
        try {
            if (!(entity instanceof ServerPlayerEntity victim)) return true;
            if (!(src.getAttacker() instanceof ServerPlayerEntity attacker)) return true;
            if (src.getSource() != attacker || !src.isOf(DamageTypes.PLAYER_ATTACK)) return true; // melee only
            if (victim == attacker) return true;
            ItemStack held = attacker.getMainHandStack();
            if (!SwordItem.isCorrupt(held)) return true;
            if (!SwordItem.owner(held).equals(attacker.getUuid().toString())) return true; // bound to summoner
            BanService.ban(victim, attacker);
            return false;
        } catch (Exception e) {
            CorruptSwordMod.LOGGER.error("Hit handler failure", e);
            return true;
        }
    }
}

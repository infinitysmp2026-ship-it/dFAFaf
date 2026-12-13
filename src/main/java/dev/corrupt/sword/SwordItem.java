package dev.corrupt.sword;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.UUID;

/** Vanilla-client-compatible "real item": a netherite sword carrying server-side custom data. */
public final class SwordItem {
    private SwordItem() {}

    public static ItemStack create(UUID owner) {
        ItemStack s = new ItemStack(Items.NETHERITE_SWORD);
        NbtCompound tag = new NbtCompound();
        tag.putBoolean("corrupt_sword", true);
        tag.putString("owner", owner.toString());
        s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
        s.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Corrupt Sword")
                .setStyle(Style.EMPTY.withColor(0x8A2BE2).withBold(true).withItalic(false)));
        s.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("Forbidden. Bound to its summoner.").formatted(Formatting.DARK_PURPLE))));
        s.set(DataComponentTypes.ITEM_MODEL, Identifier.of(CorruptSwordMod.MOD_ID, "corrupt_sword"));
        s.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        return s;
    }

    public static boolean isCorrupt(ItemStack s) {
        NbtComponent c = s.get(DataComponentTypes.CUSTOM_DATA);
        return c != null && c.copyNbt().getBoolean("corrupt_sword", false);
    }

    public static String owner(ItemStack s) {
        NbtComponent c = s.get(DataComponentTypes.CUSTOM_DATA);
        return c == null ? "" : c.copyNbt().getString("owner", "");
    }
}

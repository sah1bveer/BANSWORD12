package com.bansword;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.List;

/** Helpers for the custom heads and the Ban Sword. Everything is stored in the CUSTOM_DATA component. */
public class Items {
    static final String HEAD_UUID = "bansword_head_uuid";
    static final String HEAD_NAME = "bansword_head_name";
    static final String TARGET_UUID = "bansword_target_uuid";
    static final String TARGET_NAME = "bansword_target_name";

    private static CompoundTag data(ItemStack s) {
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        return cd == null ? new CompoundTag() : cd.copyTag();
    }

    // ---------- Heads ----------

    public static ItemStack makeHead(ServerPlayer p) {
        ItemStack head = new ItemStack(net.minecraft.world.item.Items.PLAYER_HEAD);
        String name = p.getName().getString();
        CompoundTag t = new CompoundTag();
        t.putString(HEAD_UUID, p.getStringUUID());
        t.putString(HEAD_NAME, name);
        head.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        head.set(DataComponents.ITEM_NAME, Component.literal(name + "'s Head"));
        applySkin(head, p);
        return head;
    }

    /**
     * Gives the head the player's real skin.
     * If this line ever fails to compile on a new version, just delete the body:
     * heads still work, they'll just show the default skin.
     */
    private static void applySkin(ItemStack head, ServerPlayer p) {
        head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(p.getGameProfile()));
    }

    public static String headOwnerUuid(ItemStack s) {
        if (!s.is(net.minecraft.world.item.Items.PLAYER_HEAD)) return null;
        String u = data(s).getStringOr(HEAD_UUID, "");
        return u.isEmpty() ? null : u;
    }

    // ---------- Ban Sword ----------

    public static String swordTargetUuid(ItemStack s) {
        if (!s.is(ItemTags.SWORDS)) return null;
        String u = data(s).getStringOr(TARGET_UUID, "");
        return u.isEmpty() ? null : u;
    }

    /** Anvil logic: left = sword, right = stack of heads. Returns the forged sword or null if it doesn't apply. */
    public static ItemStack tryForge(ItemStack left, ItemStack right) {
        if (left.isEmpty() || right.isEmpty()) return null;
        if (!left.is(ItemTags.SWORDS)) return null;
        if (swordTargetUuid(left) != null) return null; // already bound
        String ownerUuid = headOwnerUuid(right);
        if (ownerUuid == null) return null;
        if (right.getCount() < Config.get().headsRequired) return null;

        String ownerName = data(right).getStringOr(HEAD_NAME, "Unknown");

        ItemStack out = left.copy();
        out.setCount(1);
        CompoundTag t = data(out);
        t.putString(TARGET_UUID, ownerUuid);
        t.putString(TARGET_NAME, ownerName);
        out.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        out.set(DataComponents.ITEM_NAME, Component.literal("Ban Sword: " + ownerName).withStyle(ChatFormatting.DARK_RED));
        out.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("Bound to " + ownerName).withStyle(ChatFormatting.GRAY),
                Component.literal("Kill them with this blade to seal their fate.").withStyle(ChatFormatting.DARK_GRAY)
        )));
        out.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return out;
    }
}

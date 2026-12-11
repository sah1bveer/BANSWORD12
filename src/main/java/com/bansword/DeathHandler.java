package com.bansword;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DeathHandler {

    public static void onDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer victim)) return;
        Level level = victim.level();

        // 1) Every player death drops that player's head
        ItemEntity drop = new ItemEntity(level, victim.getX(), victim.getY() + 0.5, victim.getZ(), Items.makeHead(victim));
        level.addFreshEntity(drop);

        // 2) Ban Sword check: killer's main hand must hold a sword bound to this victim
        if (source.getEntity() instanceof ServerPlayer killer && killer != victim) {
            ItemStack weapon = killer.getMainHandItem();
            String target = Items.swordTargetUuid(weapon);
            if (target != null && target.equals(victim.getStringUUID())) {
                punish(killer, victim);
            }
        }
    }

    private static void punish(ServerPlayer killer, ServerPlayer victim) {
        MinecraftServer server = killer.level().getServer();
        if (server == null) return;
        Config cfg = Config.get();

        Ledger.Entry e = new Ledger.Entry();
        e.victimUuid = victim.getStringUUID();
        e.victimName = victim.getName().getString();
        e.bannerUuid = killer.getStringUUID();
        e.bannerName = killer.getName().getString();
        e.limbo = cfg.isLimbo();
        Ledger.add(e);

        String verb = e.limbo ? "has been cast into LIMBO" : "has been BANNED";
        server.getPlayerList().broadcastSystemMessage(
                Component.literal(e.victimName + " " + verb + " by " + e.bannerName + "'s Ban Sword!")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                false);

        if (!e.limbo) {
            // Uses the vanilla /ban command so it shows up in the normal ban list
            server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack(),
                    "ban " + e.victimName + " " + cfg.banReason);
        }
        // LIMBO is applied in LimboHandler when the victim respawns (they're still dead right now)
    }
}

package com.bansword;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class LimboHandler {
    /** Called on join and respawn. Players in limbo are forced into spectator mode. */
    public static void apply(ServerPlayer player) {
        if (Ledger.isInLimbo(player.getStringUUID())) {
            player.setGameMode(GameType.SPECTATOR);
            player.sendSystemMessage(Component.literal(
                    "You are in limbo. Someone must collect " + Config.get().headsRequired
                            + " heads of the player who banished you to bring you back.")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}

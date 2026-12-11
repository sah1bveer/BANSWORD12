package com.bansword;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class ReviveHandler {

    /**
     * Hold N heads of a player who banned someone, right-click (air, or sneak+click on a block)
     * and that banner's most recent victim is freed.
     */
    public static InteractionResult onUse(Player player, Level level, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;

        ItemStack stack = player.getItemInHand(hand);
        String bannerUuid = Items.headOwnerUuid(stack);
        if (bannerUuid == null) return InteractionResult.PASS;

        int needed = Config.get().headsRequired;
        if (stack.getCount() < needed) return InteractionResult.PASS;

        Ledger.Entry entry = Ledger.latestBannedBy(bannerUuid);
        if (entry == null) return InteractionResult.PASS; // this head's owner hasn't banned anyone, so it's just a head

        MinecraftServer server = level.getServer();
        if (server == null) return InteractionResult.PASS;

        stack.shrink(needed);
        Ledger.remove(entry);

        if (entry.limbo) {
            try {
                ServerPlayer target = server.getPlayerList().getPlayer(UUID.fromString(entry.victimUuid));
                if (target != null) {
                    target.setGameMode(GameType.SURVIVAL);
                }
            } catch (IllegalArgumentException ignored) {
            }
        } else {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "pardon " + entry.victimName);
        }

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(sp.getName().getString() + " avenged " + entry.victimName + "! "
                        + entry.bannerName + "'s heads broke the curse.")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                false);
        return InteractionResult.SUCCESS;
    }
}

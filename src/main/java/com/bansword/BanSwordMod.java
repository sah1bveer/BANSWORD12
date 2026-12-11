package com.bansword;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BanSwordMod implements ModInitializer {
    public static final String MOD_ID = "bansword";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Config.load();
        Ledger.load();

        // 1) Drop a head on death + 3rd-kill punishment check
        ServerLivingEntityEvents.AFTER_DEATH.register(DeathHandler::onDeath);

        // 2) Revive: right-click (air) with 2+ heads of the banner. Sneak + right-click works on blocks too.
        UseItemCallback.EVENT.register(ReviveHandler::onUse);
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                player.isShiftKeyDown() ? ReviveHandler.onUse(player, level, hand) : InteractionResult.PASS);

        // 3) Keep limbo players in spectator across respawns and relogs
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> LimboHandler.apply(newPlayer));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> LimboHandler.apply(handler.getPlayer()));

        LOGGER.info("Ban Sword loaded. Punishment mode: {}", Config.get().punishment);
    }
}

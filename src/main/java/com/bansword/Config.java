package com.bansword;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Config file lives at config/bansword.json */
public class Config {
    /** "BAN" = real server ban (vanilla ban list). "LIMBO" = forced spectator mode, even after relog. */
    public String punishment = "BAN";
    public String banReason = "Slain by a Ban Sword";
    /** How many heads are needed to forge the sword AND to revive someone. */
    public int headsRequired = 2;
    /** XP levels the anvil charges for forging. */
    public int anvilLevelCost = 10;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    public boolean isLimbo() {
        return "LIMBO".equalsIgnoreCase(punishment);
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("bansword.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                Config loaded = GSON.fromJson(Files.readString(p), Config.class);
                if (loaded != null) instance = loaded;
            }
            Files.writeString(p, GSON.toJson(instance)); // write back so new options appear
        } catch (Exception e) {
            BanSwordMod.LOGGER.error("Could not load config", e);
        }
    }
}

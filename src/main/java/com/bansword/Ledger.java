package com.bansword;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Remembers who is banned/in limbo and who did it. Saved to config/bansword_ledger.json */
public class Ledger {
    public static class Entry {
        public String victimUuid;
        public String victimName;
        public String bannerUuid;
        public String bannerName;
        public boolean limbo;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<Entry> entries = new ArrayList<>();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("bansword_ledger.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                List<Entry> loaded = GSON.fromJson(Files.readString(p), new TypeToken<List<Entry>>() {}.getType());
                if (loaded != null) entries = loaded;
            }
        } catch (Exception e) {
            BanSwordMod.LOGGER.error("Could not load ledger", e);
        }
    }

    private static void save() {
        try {
            Files.writeString(path(), GSON.toJson(entries));
        } catch (Exception e) {
            BanSwordMod.LOGGER.error("Could not save ledger", e);
        }
    }

    public static void add(Entry e) {
        entries.removeIf(x -> x.victimUuid.equals(e.victimUuid));
        entries.add(e);
        save();
    }

    public static void remove(Entry e) {
        entries.remove(e);
        save();
    }

    /** Most recent victim banned by this banner. */
    public static Entry latestBannedBy(String bannerUuid) {
        for (int i = entries.size() - 1; i >= 0; i--) {
            if (entries.get(i).bannerUuid.equals(bannerUuid)) return entries.get(i);
        }
        return null;
    }

    public static boolean isInLimbo(String victimUuid) {
        for (Entry e : entries) {
            if (e.limbo && e.victimUuid.equals(victimUuid)) return true;
        }
        return false;
    }
}

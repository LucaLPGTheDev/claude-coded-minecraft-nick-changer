package com.scriptedsmp.nick;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NickStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, String> NICKS = new ConcurrentHashMap<>();
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("scriptednick.json");
    }

    public static String get(UUID id) { return NICKS.get(id); }

    public static void set(UUID id, String nick) { NICKS.put(id, nick); save(); }

    public static void remove(UUID id) { NICKS.remove(id); save(); }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            try (Reader r = Files.newBufferedReader(file())) {
                Map<UUID, String> m = GSON.fromJson(r, new TypeToken<Map<UUID, String>>() {}.getType());
                NICKS.clear();
                if (m != null) NICKS.putAll(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(NICKS, w);
        } catch (Exception e) { e.printStackTrace(); }
    }
}

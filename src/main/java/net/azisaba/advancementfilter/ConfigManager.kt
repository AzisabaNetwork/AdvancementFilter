package net.azisaba.advancementfilter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ConfigManager {
    private final File file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Set<UUID> hiddenPlayers = new HashSet<>();

    public ConfigManager(File dataFolder) {
        this.file = new File(dataFolder, "hidden_players.json");
        if (!dataFolder.exists()) dataFolder.mkdirs();
        load();
    }

    public void load() {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8)) {
            Set<UUID> loaded = gson.fromJson(reader, new TypeToken<Set<UUID>>(){}.getType());
            if (loaded != null) hiddenPlayers = loaded;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try (Writer writer = new OutputStreamWriter(Files.newOutputStream(file.toPath()), StandardCharsets.UTF_8)) {
            gson.toJson(hiddenPlayers, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isHidden(UUID uuid) {
        return hiddenPlayers.contains(uuid);
    }

    public void toggle(UUID uuid) {
        if (hiddenPlayers.contains(uuid)) hiddenPlayers.remove(uuid);
        else hiddenPlayers.add(uuid);
        save(); // 変更のたびに保存
    }
}

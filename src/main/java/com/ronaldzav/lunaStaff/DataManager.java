package com.ronaldzav.lunaStaff;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DataManager {

    private final LunaStaff plugin;
    private final Path dataFile;
    private final ConcurrentHashMap<UUID, String> playerDefaults = new ConcurrentHashMap<>();

    public DataManager(LunaStaff plugin, Path dataDirectory) {
        this.plugin = plugin;
        File databaseDir = new File(dataDirectory.toFile(), "database");
        if (!databaseDir.exists()) {
            databaseDir.mkdirs();
        }
        this.dataFile = databaseDir.toPath().resolve("local.json");
    }

    public void loadData() {
        if (!Files.exists(dataFile)) {
            return;
        }
        try {
            String content = Files.readString(dataFile);
            // Simple manual JSON parsing for {"uuid":"channel",...}
            content = content.trim();
            if (content.startsWith("{") && content.endsWith("}")) {
                content = content.substring(1, content.length() - 1); // remove braces
                if (!content.trim().isEmpty()) {
                    String[] pairs = content.split(",");
                    for (String pair : pairs) {
                        String[] keyValue = pair.split(":");
                        if (keyValue.length == 2) {
                            String uuidStr = keyValue[0].trim().replace("\"", "");
                            String channelId = keyValue[1].trim().replace("\"", "");
                            try {
                                playerDefaults.put(UUID.fromString(uuidStr), channelId);
                            } catch (IllegalArgumentException e) {
                                // Ignore invalid UUIDs
                            }
                        }
                    }
                }
            }
            plugin.getLogger().info("Loaded " + playerDefaults.size() + " player data entries.");
        } catch (IOException e) {
            plugin.getLogger().error("Could not load data from local.json", e);
        }
    }

    public void saveData() {
        try {
            // Simple manual JSON building
            String content = playerDefaults.entrySet().stream()
                    .map(entry -> "\"" + entry.getKey().toString() + "\":\"" + entry.getValue() + "\"")
                    .collect(Collectors.joining(",", "{", "}"));
            Files.writeString(dataFile, content);
        } catch (IOException e) {
            plugin.getLogger().error("Could not save data to local.json", e);
        }
    }

    public String getPlayerDefault(UUID uuid) {
        return playerDefaults.get(uuid);
    }

    public void setPlayerDefault(UUID uuid, String channelId) {
        playerDefaults.put(uuid, channelId);
        saveData();
    }
}

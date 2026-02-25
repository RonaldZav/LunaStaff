package com.ronaldzav.lunaStaff;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.dvs.versioning.BasicVersioning;
import dev.dejvokep.boostedyaml.settings.dumper.DumperSettings;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ConfigManager {

    private final LunaStaff plugin;
    private final Path dataDirectory;
    private YamlDocument config;
    private YamlDocument groups;
    private YamlDocument discord;
    private YamlDocument lang;
    private YamlDocument channels;

    public ConfigManager(LunaStaff plugin, Path dataDirectory) {
        this.plugin = plugin;
        this.dataDirectory = dataDirectory;
    }

    public void loadConfigs() {
        try {
            config = YamlDocument.create(new File(dataDirectory.toFile(), "config.yml"),
                    plugin.getClass().getResourceAsStream("/config.yml"),
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(),
                    DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version")).build());

            groups = YamlDocument.create(new File(dataDirectory.toFile(), "groups.yml"),
                    plugin.getClass().getResourceAsStream("/groups.yml"),
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(),
                    DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version")).build());

            discord = YamlDocument.create(new File(dataDirectory.toFile(), "discord.yml"),
                    plugin.getClass().getResourceAsStream("/discord.yml"),
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(),
                    DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version")).build());

            channels = YamlDocument.create(new File(dataDirectory.toFile(), "channels.yml"),
                    plugin.getClass().getResourceAsStream("/channels.yml"),
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(),
                    DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version")).build());

            // Load language based on config
            String langCode = config.getString("language", "en");
            String langFile = "lang/" + langCode + ".yml";
            
            // Fallback to en.yml if the specified language file doesn't exist in resources
            if (plugin.getClass().getResourceAsStream("/" + langFile) == null) {
                plugin.getLogger().warn("Language file " + langFile + " not found in resources. Falling back to en.yml");
                langFile = "lang/en.yml";
            }

            lang = YamlDocument.create(new File(dataDirectory.toFile(), langFile),
                    plugin.getClass().getResourceAsStream("/" + langFile),
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(),
                    DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version")).build());

        } catch (IOException e) {
            plugin.getLogger().error("Error loading configuration files", e);
        }
    }

    public YamlDocument getConfig() {
        return config;
    }

    public YamlDocument getGroups() {
        return groups;
    }

    public YamlDocument getDiscord() {
        return discord;
    }

    public YamlDocument getLang() {
        return lang;
    }

    public YamlDocument getChannels() {
        return channels;
    }
}

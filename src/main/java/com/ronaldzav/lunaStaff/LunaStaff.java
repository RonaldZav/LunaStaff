package com.ronaldzav.lunaStaff;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.nio.file.Path;

@Plugin(id = "lunastaff", name = "LunaStaff", version = "1.0-SNAPSHOT",
        description = "A Velocity plugin for staff chat and Discord integration",
        authors = {"RonaldZav"})
public class LunaStaff {

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private ConfigManager configManager;
    private DiscordManager discordManager;
    private ChannelManager channelManager;
    private DataManager dataManager;

    @Inject
    public LunaStaff(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        logger.info("LunaStaff is initializing...");

        configManager = new ConfigManager(this, dataDirectory);
        configManager.loadConfigs();

        dataManager = new DataManager(this, dataDirectory);
        dataManager.loadData();

        channelManager = new ChannelManager(this);
        discordManager = new DiscordManager(this);

        server.getCommandManager().register(
                server.getCommandManager().metaBuilder("staffchat").aliases("sc").build(),
                new StaffChatCommand(this)
        );

        server.getCommandManager().register(
                server.getCommandManager().metaBuilder("chat").build(),
                new ChatCommand(this)
        );

        server.getCommandManager().register(
                server.getCommandManager().metaBuilder("lunastaff").aliases("ls").build(),
                new LunaStaffCommand(this)
        );

        // Register the chat listener
        server.getEventManager().register(this, new ChatListener(this));

        logger.info("LunaStaff has been enabled!");
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        if (dataManager != null) {
            logger.info("LunaStaff is saving data...");
            dataManager.saveData();
        }
        logger.info("LunaStaff has been disabled!");
    }

    public ProxyServer getServer() {
        return server;
    }

    public Logger getLogger() {
        return logger;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DiscordManager getDiscordManager() {
        return discordManager;
    }

    public ChannelManager getChannelManager() {
        return channelManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }
}

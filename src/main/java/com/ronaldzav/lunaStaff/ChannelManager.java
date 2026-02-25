package com.ronaldzav.lunaStaff;

import com.velocitypowered.api.proxy.Player;
import dev.dejvokep.boostedyaml.block.implementation.Section;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChannelManager {

    private final LunaStaff plugin;
    // UUID -> Channel ID
    private final Map<UUID, String> playerChannels = new HashMap<>();
    private final Map<UUID, Boolean> staffChatToggled = new HashMap<>();

    public ChannelManager(LunaStaff plugin) {
        this.plugin = plugin;
    }

    public String getDefaultChannel() {
        Section channelsSection = plugin.getConfigManager().getChannels().getSection("channels");
        if (channelsSection == null) {
            return "global";
        }
        for (Object key : channelsSection.getKeys()) {
            String channelId = key.toString();
            if (plugin.getConfigManager().getChannels().getBoolean("channels." + channelId + ".default")) {
                return channelId;
            }
        }
        return "global"; // Fallback
    }

    public String getPlayerChannel(Player player) {
        return playerChannels.getOrDefault(player.getUniqueId(), getPlayerDefault(player));
    }

    public void setPlayerChannel(Player player, String channelId) {
        playerChannels.put(player.getUniqueId(), channelId);
    }

    public String getPlayerDefault(Player player) {
        String savedDefault = plugin.getDataManager().getPlayerDefault(player.getUniqueId());
        if (savedDefault != null && hasChannelPermission(player, savedDefault)) {
            return savedDefault;
        }
        return getDefaultChannel();
    }

    public void setPlayerDefault(Player player, String channelId) {
        plugin.getDataManager().setPlayerDefault(player.getUniqueId(), channelId);
    }

    public boolean isStaffChatToggled(Player player) {
        return staffChatToggled.getOrDefault(player.getUniqueId(), false);
    }

    public void toggleStaffChat(Player player) {
        boolean current = isStaffChatToggled(player);
        staffChatToggled.put(player.getUniqueId(), !current);
    }

    public boolean hasChannelPermission(Player player, String channelId) {
        String permission = plugin.getConfigManager().getChannels().getString("channels." + channelId + ".permission");
        return permission == null || player.hasPermission(permission);
    }
    
    public String getChannelDisplayName(String channelId) {
        return plugin.getConfigManager().getChannels().getString("channels." + channelId + ".display-name", channelId);
    }

    public boolean isChannelPrivate(String channelId) {
        return plugin.getConfigManager().getChannels().getBoolean("channels." + channelId + ".private", false);
    }
}

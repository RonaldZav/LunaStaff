package com.ronaldzav.lunaStaff;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Map;

public class ChatListener {

    private final LunaStaff plugin;

    public ChatListener(LunaStaff plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onPlayerChat(PlayerChatEvent event) {
        Player player = event.getPlayer();

        // Check if player has staff chat toggled on
        if (plugin.getChannelManager().isStaffChatToggled(player)) {
            // Check if it's a command (starts with /), we usually don't want to intercept commands
            // unless you want to block commands while in staff chat mode (usually not recommended)
            // Velocity's PlayerChatEvent might not fire for commands depending on version/config, 
            // but it's good practice to check if the message is just text.
            // In Velocity 3.x, PlayerChatEvent is for chat messages.
            
            String message = event.getMessage();
            
            // If it's a command, let it pass
            if (message.startsWith("/")) {
                return;
            }

            // Cancel the public chat event
            event.setResult(PlayerChatEvent.ChatResult.denied());

            // Send to staff chat
            String group = getPlayerGroup(player);
            String channelId = plugin.getChannelManager().getPlayerChannel(player);

            // Reuse the logic from StaffChatCommand
            broadcastStaffMessage(player, group, channelId, message);
            plugin.getDiscordManager().sendToDiscord(player.getUsername(), group, channelId, message);
        }
    }

    // Helper methods duplicated from StaffChatCommand (could be moved to a utility class to avoid duplication)
    private String getPlayerGroup(Player player) {
        // We need to access the config safely. 
        // Using the same logic as in StaffChatCommand but adapted for the listener context
        try {
            var groupsSection = plugin.getConfigManager().getGroups().getSection("groups");
            if (groupsSection != null) {
                for (Object key : groupsSection.getKeys()) {
                    String groupId = key.toString();
                    String permission = plugin.getConfigManager().getGroups().getString("groups." + groupId + ".permission");
                    if (player.hasPermission(permission)) {
                        return plugin.getConfigManager().getGroups().getString("groups." + groupId + ".display-name");
                    }
                }
            }
        } catch (Exception e) {
            plugin.getLogger().error("Error getting player group in ChatListener", e);
        }
        return "Staff";
    }

    private void broadcastStaffMessage(Player sender, String group, String channelId, String message) {
        String format = plugin.getConfigManager().getConfig().getString("chat-format");
        String prefix = plugin.getConfigManager().getConfig().getString("prefix");
        String channelName = plugin.getChannelManager().getChannelDisplayName(channelId);

        String formattedMessage = format
                .replace("%group%", group)
                .replace("%player%", sender.getUsername())
                .replace("%message%", message)
                .replace("%channel%", channelName);

        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(prefix + formattedMessage);

        for (Player player : plugin.getServer().getAllPlayers()) {
            if (plugin.getChannelManager().hasChannelPermission(player, channelId)) {
                player.sendMessage(component);
            }
        }
        
        plugin.getLogger().info("[StaffChat][" + channelId + "] " + sender.getUsername() + ": " + message);
    }
}

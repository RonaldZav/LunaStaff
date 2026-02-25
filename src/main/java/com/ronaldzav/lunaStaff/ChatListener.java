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

        if (plugin.getChannelManager().isStaffChatToggled(player)) {
            
            String message = event.getMessage();

            if (message.startsWith("/")) {
                return;
            }

            event.setResult(PlayerChatEvent.ChatResult.denied());

            String group = getPlayerGroup(player);
            String channelId = plugin.getChannelManager().getPlayerChannel(player);

            broadcastStaffMessage(player, group, channelId, message);
            plugin.getDiscordManager().sendToDiscord(player.getUsername(), group, channelId, message);
        }
    }

    private String getPlayerGroup(Player player) {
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

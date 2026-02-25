package com.ronaldzav.lunaStaff;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class StaffChatCommand implements SimpleCommand {

    private final LunaStaff plugin;

    public StaffChatCommand(LunaStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        if (!(source instanceof Player)) {
            source.sendMessage(Component.text("Solo jugadores pueden usar este comando."));
            return;
        }

        Player player = (Player) source;

        if (!hasPermission(player)) {
            player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                    plugin.getConfigManager().getLang().getString("no-permission")
            ));
            return;
        }

        if (args.length == 0) {
            // Toggle staff chat
            plugin.getChannelManager().toggleStaffChat(player);
            boolean enabled = plugin.getChannelManager().isStaffChatToggled(player);
            
            if (enabled) {
                player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                        plugin.getConfigManager().getLang().getString("toggle-enabled")
                ));
            } else {
                player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                        plugin.getConfigManager().getLang().getString("toggle-disabled")
                ));
            }
            return;
        }

        String message = String.join(" ", args);
        String group = getPlayerGroup(player);
        String channelId = plugin.getChannelManager().getPlayerChannel(player);

        broadcastStaffMessage(player, group, channelId, message);
        plugin.getDiscordManager().sendToDiscord(player.getUsername(), group, channelId, message);
    }

    private boolean hasPermission(Player player) {
        // Check if player has permission for ANY staff group
        Section groupsSection = plugin.getConfigManager().getGroups().getSection("groups");
        if (groupsSection == null) return false;

        for (Object key : groupsSection.getKeys()) {
            String groupId = key.toString();
            String permission = plugin.getConfigManager().getGroups().getString("groups." + groupId + ".permission");
            if (player.hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    private String getPlayerGroup(Player player) {
        Section groupsSection = plugin.getConfigManager().getGroups().getSection("groups");
        if (groupsSection != null) {
            for (Object key : groupsSection.getKeys()) {
                String groupId = key.toString();
                String permission = plugin.getConfigManager().getGroups().getString("groups." + groupId + ".permission");
                if (player.hasPermission(permission)) {
                    return plugin.getConfigManager().getGroups().getString("groups." + groupId + ".display-name");
                }
            }
        }
        return "Staff"; // Default fallback
    }

    private void broadcastStaffMessage(Player sender, String group, String channelId, String message) {
        String format = plugin.getConfigManager().getConfig().getString("chat-format");
        String prefix = plugin.getConfigManager().getConfig().getString("prefix");
        String channelName = plugin.getChannelManager().getChannelDisplayName(channelId);

        String formattedMessage = format
                .replace("%group%", group)
                .replace("%player%", sender.getUsername())
                .replace("%message%", message)
                .replace("%channel%", channelName); // Added channel placeholder support

        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(prefix + formattedMessage);

        for (Player player : plugin.getServer().getAllPlayers()) {
            // Only send to players who have permission for this specific channel
            if (plugin.getChannelManager().hasChannelPermission(player, channelId)) {
                player.sendMessage(component);
            }
        }
        
        // Log to console as well
        plugin.getLogger().info("[StaffChat][" + channelId + "] " + sender.getUsername() + ": " + message);
    }
}

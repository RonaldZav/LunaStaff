package com.ronaldzav.lunaStaff;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class DiscordManager {

    private final LunaStaff plugin;
    private static final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)[&§][0-9A-FK-OR]");

    public DiscordManager(LunaStaff plugin) {
        this.plugin = plugin;
    }

    public void sendToDiscord(String player, String group, String channelId, String message) {
        if (!plugin.getConfigManager().getDiscord().getBoolean("enabled")) {
            return;
        }

        // Check if channel is private (Discord logging disabled)
        if (plugin.getChannelManager().isChannelPrivate(channelId)) {
            return;
        }

        String webhookUrl = plugin.getConfigManager().getDiscord().getString("webhook-url");
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            return;
        }

        String username = plugin.getConfigManager().getDiscord().getString("username", "LunaStaff Bot");
        String avatarUrl = plugin.getConfigManager().getDiscord().getString("avatar-url", "");
        String contentFormat = plugin.getConfigManager().getDiscord().getString("message-format", "**[%group%]** %player%: %message%");
        String channelName = plugin.getChannelManager().getChannelDisplayName(channelId);

        // Strip colors before replacing
        String cleanGroup = stripColor(group);
        String cleanChannel = stripColor(channelName);
        String cleanMessage = stripColor(message);
        String cleanPlayer = stripColor(player);

        String content = contentFormat.replace("%player%", cleanPlayer)
                .replace("%group%", cleanGroup)
                .replace("%message%", cleanMessage)
                .replace("%channel%", cleanChannel);

        // Simple JSON construction to avoid extra dependencies for now
        String json = "{"
                + "\"username\": \"" + escapeJson(username) + "\","
                + "\"avatar_url\": \"" + escapeJson(avatarUrl) + "\","
                + "\"content\": \"" + escapeJson(content) + "\""
                + "}";

        plugin.getServer().getScheduler().buildTask(plugin, () -> {
            try {
                URL url = new URL(webhookUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; utf-8");
                connection.setDoOutput(true);

                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = json.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int responseCode = connection.getResponseCode();
                if (responseCode < 200 || responseCode >= 300) {
                    plugin.getLogger().warn("Failed to send Discord webhook. Response code: " + responseCode);
                }

            } catch (Exception e) {
                plugin.getLogger().error("Error sending Discord webhook", e);
            }
        }).schedule();
    }

    private String stripColor(String input) {
        if (input == null) return "";
        return STRIP_COLOR_PATTERN.matcher(input).replaceAll("");
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

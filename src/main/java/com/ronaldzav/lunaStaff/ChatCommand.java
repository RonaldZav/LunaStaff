package com.ronaldzav.lunaStaff;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class ChatCommand implements SimpleCommand {

    private final LunaStaff plugin;

    public ChatCommand(LunaStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        if (!(source instanceof Player)) {
            source.sendMessage(Component.text(plugin.getConfigManager().getLang().getString("only-players")));
            return;
        }

        Player player = (Player) source;
        String[] args = invocation.arguments();

        if (args.length > 0) {
            // Handle subcommands for clicking
            if (args[0].equalsIgnoreCase("select") && args.length > 1) {
                String channelId = args[1];
                if (plugin.getChannelManager().hasChannelPermission(player, channelId)) {
                    plugin.getChannelManager().setPlayerChannel(player, channelId);
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                            plugin.getConfigManager().getLang().getString("channel-selected") + 
                            plugin.getChannelManager().getChannelDisplayName(channelId)
                    ));
                } else {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                            plugin.getConfigManager().getLang().getString("channel-no-permission")
                    ));
                }
                return;
            }
            if (args[0].equalsIgnoreCase("default") && args.length > 1) {
                String channelId = args[1];
                if (plugin.getChannelManager().hasChannelPermission(player, channelId)) {
                    plugin.getChannelManager().setPlayerDefault(player, channelId);
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                            plugin.getConfigManager().getLang().getString("channel-default-set") + 
                            plugin.getChannelManager().getChannelDisplayName(channelId)
                    ));
                } else {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                            plugin.getConfigManager().getLang().getString("channel-no-permission")
                    ));
                }
                return;
            }
        }

        // Show Menu
        player.sendMessage(Component.text("====================================", NamedTextColor.DARK_GRAY));
        player.sendMessage(Component.text(plugin.getConfigManager().getLang().getString("menu-header"), NamedTextColor.AQUA, TextDecoration.BOLD));
        player.sendMessage(Component.empty());

        Section channelsSection = plugin.getConfigManager().getChannels().getSection("channels");
        String currentChannel = plugin.getChannelManager().getPlayerChannel(player);
        String defaultChannel = plugin.getChannelManager().getPlayerDefault(player);

        if (channelsSection != null) {
            for (Object key : channelsSection.getKeys()) {
                String channelId = key.toString();
                if (!plugin.getChannelManager().hasChannelPermission(player, channelId)) continue;

                String displayName = plugin.getChannelManager().getChannelDisplayName(channelId);
                boolean isCurrent = currentChannel.equals(channelId);
                boolean isDefault = defaultChannel.equals(channelId);

                Component channelComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(displayName);
                
                // Removed the green color logic for current channel on the name itself
                // if (isCurrent) {
                //    channelComponent = channelComponent.decoration(TextDecoration.BOLD, true).color(NamedTextColor.GREEN);
                // }

                Component selectButton;
                if (isCurrent) {
                    selectButton = LegacyComponentSerializer.legacyAmpersand().deserialize(
                            plugin.getConfigManager().getLang().getString("menu-selected-button", "&a[Selected]")
                    );
                } else {
                    selectButton = LegacyComponentSerializer.legacyAmpersand().deserialize(
                            plugin.getConfigManager().getLang().getString("menu-select-button", "&e[Select]")
                    ).hoverEvent(HoverEvent.showText(Component.text(plugin.getConfigManager().getLang().getString("menu-select-hover"))))
                     .clickEvent(ClickEvent.runCommand("/chat select " + channelId));
                }

                Component defaultButton = Component.text(isDefault ? "[★]" : "[☆]", isDefault ? NamedTextColor.GOLD : NamedTextColor.GRAY)
                        .hoverEvent(HoverEvent.showText(Component.text(plugin.getConfigManager().getLang().getString("menu-default-hover"))))
                        .clickEvent(ClickEvent.runCommand("/chat default " + channelId));

                player.sendMessage(Component.text("  ")
                        .append(defaultButton)
                        .append(Component.text(" "))
                        .append(channelComponent)
                        .append(Component.text(" - ", NamedTextColor.DARK_GRAY))
                        .append(selectButton));
            }
        }

        player.sendMessage(Component.empty());
        player.sendMessage(Component.text("====================================", NamedTextColor.DARK_GRAY));
    }
}

package com.ronaldzav.lunaStaff;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;

public class LunaStaffCommand implements SimpleCommand {

    private final LunaStaff plugin;

    public LunaStaffCommand(LunaStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        if (args.length == 0) {
            sendUsage(source);
            return;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                handleReload(source);
                break;
            case "status":
                handleStatus(source);
                break;
            case "about":
                handleAbout(source);
                break;
            default:
                sendUsage(source);
                break;
        }
    }

    private void sendUsage(CommandSource source) {
        source.sendMessage(Component.text("Usage: /lunastaff <reload|status|about>", NamedTextColor.RED));
    }

    private void handleReload(CommandSource source) {
        if (source instanceof Player && !source.hasPermission("lunastaff.admin")) {
            source.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                    plugin.getConfigManager().getLang().getString("no-permission")
            ));
            return;
        }

        plugin.getConfigManager().loadConfigs();
        source.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                plugin.getConfigManager().getLang().getString("reload-success")
        ));
    }

    private void handleAbout(CommandSource source) {
        source.sendMessage(Component.text("====================================", NamedTextColor.DARK_GRAY));
        source.sendMessage(Component.text("LunaStaff", NamedTextColor.AQUA, TextDecoration.BOLD)
                .append(Component.text(" v" + plugin.getClass().getAnnotation(com.velocitypowered.api.plugin.Plugin.class).version(), NamedTextColor.GRAY)));
        source.sendMessage(Component.empty());
        source.sendMessage(Component.text("Developed by: ", NamedTextColor.GRAY)
                .append(Component.text("RonaldZav", NamedTextColor.GOLD)));
        source.sendMessage(Component.text("====================================", NamedTextColor.DARK_GRAY));
    }

    private void handleStatus(CommandSource source) {
        if (source instanceof Player && !source.hasPermission("lunastaff.status")) {
            source.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(
                    plugin.getConfigManager().getLang().getString("no-permission")
            ));
            return;
        }

        source.sendMessage(Component.text("====================================", NamedTextColor.DARK_GRAY));
        source.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(plugin.getConfigManager().getLang().getString("status-header")));
        source.sendMessage(Component.empty());

        Section groupsSection = plugin.getConfigManager().getGroups().getSection("groups");
        if (groupsSection == null) {
            source.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(plugin.getConfigManager().getLang().getString("status-no-groups")));
            return;
        }

        List<Player> processedPlayers = new ArrayList<>();
        boolean anyStaffFound = false;

        // Iterate through groups in order (priority)
        for (Object key : groupsSection.getKeys()) {
            String groupId = key.toString();
            String displayName = plugin.getConfigManager().getGroups().getString("groups." + groupId + ".display-name");
            String permission = plugin.getConfigManager().getGroups().getString("groups." + groupId + ".permission");

            List<String> staffInGroup = new ArrayList<>();

            for (Player player : plugin.getServer().getAllPlayers()) {
                // If player already listed in a higher priority group, skip
                if (processedPlayers.contains(player)) continue;

                if (player.hasPermission(permission)) {
                    staffInGroup.add(player.getUsername());
                    processedPlayers.add(player);
                }
            }

            if (!staffInGroup.isEmpty()) {
                anyStaffFound = true;
                Component groupHeader = LegacyComponentSerializer.legacyAmpersand().deserialize(displayName + "&8: &f");
                Component playerList = Component.text(String.join(", ", staffInGroup), NamedTextColor.WHITE);
                source.sendMessage(groupHeader.append(playerList));
            }
        }

        if (!anyStaffFound) {
            source.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(plugin.getConfigManager().getLang().getString("status-no-staff")));
        }

        source.sendMessage(Component.empty());
        source.sendMessage(Component.text("====================================", NamedTextColor.DARK_GRAY));
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("lunastaff.use");
    }
}

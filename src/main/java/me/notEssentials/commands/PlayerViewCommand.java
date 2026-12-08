package me.notEssentials.commands;

import me.notEssentials.gui.PlayerProfileGUI;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class PlayerViewCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final String PERMISSION = "not.playerview.admin";

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player viewer)) {
            sender.sendMessage(MM.deserialize("<red>Only players can use this command.</red>"));
            return true;
        }

        if (!viewer.hasPermission(PERMISSION)) {
            viewer.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
            return true;
        }

        if (args.length != 1) {
            viewer.sendMessage(MM.deserialize("<gray>Usage: </gray><aqua>/" + label + " <player></aqua>"));
            return true;
        }

        Player onlineTarget = Bukkit.getPlayerExact(args[0]);
        if (onlineTarget != null) {
            PlayerProfileGUI.open(viewer, onlineTarget);
            return true;
        }

        OfflinePlayer offlineTarget = Bukkit.getOfflinePlayerIfCached(args[0]);
        if (offlineTarget == null || !offlineTarget.hasPlayedBefore()) {
            viewer.sendMessage(MM.deserialize("<red>Player not found or has never joined this server.</red>"));
            return true;
        }

        PlayerProfileGUI.open(viewer, offlineTarget);
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission(PERMISSION)) {
            String prefix = args[0].toLowerCase();
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(prefix))
                    .toList();
        }
        return List.of();
    }
}

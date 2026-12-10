package me.notEssentials.commands;

import me.notEssentials.NotEssentials;
import me.notEssentials.managers.TabManager;
import me.notEssentials.managers.VillageManager;
import me.notEssentials.managers.WaystoneManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class NotEssentialsCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final String PERMISSION = "not.admin";
    private final NotEssentials plugin;
    private final TabManager tabManager;
    private final VillageManager villageManager;
    private final WaystoneManager waystoneManager;

    public NotEssentialsCommand(NotEssentials plugin, TabManager tabManager, VillageManager villageManager, WaystoneManager waystoneManager) {
        this.plugin = plugin;
        this.tabManager = tabManager;
        this.villageManager = villageManager;
        this.waystoneManager = waystoneManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("not.reload")) {
            sender.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            tabManager.reload();
            villageManager.load();
            waystoneManager.load();
            waystoneManager.refreshAllWaystoneSkins();
            sender.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <green>All configurations reloaded.</green>"
            ));
            return true;
        }

        sender.sendMessage(MM.deserialize("<gray>Usage: </gray><aqua>/" + label + " reload</aqua>"));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission(PERMISSION)) {
            return List.of("reload");
        }
        return List.of();
    }
}

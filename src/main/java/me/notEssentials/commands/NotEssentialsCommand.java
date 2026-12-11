package me.notEssentials.commands;

import me.notEssentials.NotEssentials;
import me.notEssentials.managers.RankManager;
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
    private final RankManager rankManager;
    private final me.notEssentials.utils.UpdateChecker updateChecker;

    public NotEssentialsCommand(NotEssentials plugin, TabManager tabManager, VillageManager villageManager, WaystoneManager waystoneManager, RankManager rankManager, me.notEssentials.utils.UpdateChecker updateChecker) {
        this.plugin = plugin;
        this.tabManager = tabManager;
        this.villageManager = villageManager;
        this.waystoneManager = waystoneManager;
        this.rankManager = rankManager;
        this.updateChecker = updateChecker;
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
            rankManager.load();
            sender.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <green>All configurations reloaded.</green>"
            ));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("update")) {
            updateChecker.downloadUpdate(sender);
            return true;
        }

        sender.sendMessage(MM.deserialize("<gray>Usage: </gray><aqua>/" + label + " <reload|update></aqua>"));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && (sender.hasPermission("not.reload") || sender.hasPermission("not.admin"))) {
            return List.of("reload", "update");
        }
        return List.of();
    }
}

package me.notEssentials.commands;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class VanishCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final Set<UUID> VANISHED = new HashSet<>();
    public static final String PERM_USE = "not.vanish";
    public static final String PERM_SEE = "not.vanish.see";

    private final NotEssentials plugin;

    public VanishCommand(NotEssentials plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize("<red>Only players can use this command.</red>"));
            return true;
        }

        if (!player.hasPermission(PERM_USE)) {
            player.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
            return true;
        }

        UUID uuid = player.getUniqueId();
        if (VANISHED.remove(uuid)) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                other.showPlayer(plugin, player);
            }
            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <gray>Vanish:</gray> <red>DISABLED</red>"
            ));
        } else {
            VANISHED.add(uuid);
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(player) && !other.hasPermission(PERM_SEE)) {
                    other.hidePlayer(plugin, player);
                }
            }
            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <gray>Vanish:</gray> <green>ENABLED</green>"
            ));
        }
        return true;
    }
}

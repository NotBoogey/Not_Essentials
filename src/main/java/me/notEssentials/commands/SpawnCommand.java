package me.notEssentials.commands;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class SpawnCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final NotEssentials plugin;

    public SpawnCommand(NotEssentials plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize("<red>Only players can use this command.</red>"));
            return true;
        }

        if (command.getName().equalsIgnoreCase("setspawn")) {
            if (!player.hasPermission("not.setspawn")) {
                player.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
                return true;
            }

            Location loc = player.getLocation();
            FileConfiguration config = plugin.getConfig();
            config.set("spawn.world", loc.getWorld().getName());
            config.set("spawn.x", loc.getX());
            config.set("spawn.y", loc.getY());
            config.set("spawn.z", loc.getZ());
            config.set("spawn.yaw", loc.getYaw());
            config.set("spawn.pitch", loc.getPitch());
            plugin.saveConfig();

            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <green>Spawn location set!</green>"
            ));
            return true;
        }

        if (!player.hasPermission("not.spawn")) {
            player.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
            return true;
        }

        FileConfiguration config = plugin.getConfig();
        String worldName = config.getString("spawn.world");
        if (worldName == null) {
            player.sendMessage(MM.deserialize("<red>Spawn has not been set yet.</red>"));
            return true;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            player.sendMessage(MM.deserialize("<red>Spawn world is not loaded.</red>"));
            return true;
        }

        double x = config.getDouble("spawn.x");
        double y = config.getDouble("spawn.y");
        double z = config.getDouble("spawn.z");
        float yaw = (float) config.getDouble("spawn.yaw");
        float pitch = (float) config.getDouble("spawn.pitch");

        player.teleport(new Location(world, x, y, z, yaw, pitch));
        player.sendMessage(MM.deserialize(
                "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <gray>Teleported to </gray><aqua>Spawn</aqua><gray>.</gray>"
        ));
        return true;
    }
}

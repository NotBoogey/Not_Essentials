package me.notEssentials.commands;

import me.notEssentials.gui.WaystoneGUI;
import me.notEssentials.managers.WaystoneManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class WaystoneCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final String PERM_ADMIN = "not.waystone.admin";
    public static final String PERM_CREATE = "not.waystone.create";
    public static final String PERM_LIST = "not.waystone.list";
    private final WaystoneManager waystoneManager;

    public WaystoneCommand(WaystoneManager waystoneManager) {
        this.waystoneManager = waystoneManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize("<red>Only players can use this command.</red>"));
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("create")) {
            if (!player.hasPermission(PERM_CREATE)) {
                player.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
                return true;
            }
            Location targetLoc = player.getLocation().getBlock().getLocation();
            if (args.length == 4) {
                try {
                    int x = Integer.parseInt(args[1]);
                    int y = Integer.parseInt(args[2]);
                    int z = Integer.parseInt(args[3]);
                    targetLoc = new Location(player.getWorld(), x, y, z);
                } catch (NumberFormatException e) {
                    player.sendMessage(MM.deserialize("<red>Invalid coordinates! Usage: /waystone create [x y z]</red>"));
                    return true;
                }
            }

            WaystoneManager.Waystone ws = waystoneManager.createWaystone("Waystone", targetLoc);
            player.playSound(targetLoc, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.2f);
            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Waystone</gradient> <dark_gray>>></dark_gray> <green>Created at </green><aqua>"
                            + ws.getX() + ", " + ws.getY() + ", " + ws.getZ() + "</aqua>"
            ));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            if (!player.hasPermission(PERM_LIST)) {
                player.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
                return true;
            }
            WaystoneGUI.openAdminList(player, waystoneManager);
            return true;
        }

        player.sendMessage(MM.deserialize("<gray>Usage: </gray><aqua>/waystone <create [x y z] | list></aqua>"));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> subs = new java.util.ArrayList<>();
            if (sender.hasPermission(PERM_CREATE)) subs.add("create");
            if (sender.hasPermission(PERM_LIST)) subs.add("list");
            return subs;
        }
        return List.of();
    }
}

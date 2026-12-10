package me.notEssentials.commands;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class GodCommand implements CommandExecutor, TabCompleter, Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final String PERM_SELF = "not.god";
    public static final String PERM_OTHERS = "not.god.others";
    private final Set<UUID> godPlayers = new HashSet<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Player target;
        if (args.length >= 1) {
            if (!sender.hasPermission(PERM_OTHERS)) {
                sender.sendMessage(MM.deserialize("<red>You do not have permission to toggle god mode for others.</red>"));
                return true;
            }
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(MM.deserialize("<red>Player not found: </red><white>" + args[0] + "</white>"));
                return true;
            }
        } else {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(MM.deserialize("<red>Specify a player from console.</red>"));
                return true;
            }
            if (!p.hasPermission(PERM_SELF)) {
                p.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
                return true;
            }
            target = p;
        }

        boolean enabled = !godPlayers.remove(target.getUniqueId());
        if (enabled) {
            godPlayers.add(target.getUniqueId());
            target.setHealth(target.getMaxHealth());
            target.setFoodLevel(20);
        }

        String state = enabled ? "<green>ENABLED</green>" : "<red>DISABLED</red>";
        target.sendMessage(MM.deserialize("<gradient:#00D4FF:#007BFF>God Mode</gradient> <dark_gray>>></dark_gray> " + state));
        if (!target.equals(sender)) {
            sender.sendMessage(MM.deserialize("<gradient:#00D4FF:#007BFF>God Mode</gradient> <dark_gray>>></dark_gray> <white>" + target.getName() + "</white> " + state));
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && godPlayers.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHunger(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player && godPlayers.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission(PERM_OTHERS)) {
            return null;
        }
        return List.of();
    }
}

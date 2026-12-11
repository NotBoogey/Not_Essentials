package me.notEssentials.commands;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class VanishCommand implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final Set<UUID> VANISHED = new HashSet<>();
    private static final Map<UUID, Boolean> PREV_ALLOW_FLIGHT = new HashMap<>();
    public static final String PERM_USE = "not.vanish";
    public static final String PERM_SEE = "not.vanish.see";

    private final NotEssentials plugin;

    public VanishCommand(NotEssentials plugin) {
        this.plugin = plugin;
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (UUID uuid : VANISHED) {
                Player p = Bukkit.getPlayer(uuid);
                if (p != null && p.isOnline()) {
                    p.sendActionBar(MM.deserialize("<yellow>You are currently vanished</yellow>"));
                }
            }
        }, 20L, 20L);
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
            Boolean prevFlight = PREV_ALLOW_FLIGHT.remove(uuid);
            if (prevFlight != null && player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
                player.setAllowFlight(prevFlight);
                if (!prevFlight) player.setFlying(false);
            }
            if (plugin.getRankManager() != null) {
                plugin.getRankManager().applyToPlayer(player);
            }
            String joinMsg = plugin.getConfig().getString(
                    "messages.join",
                    "<dark_gray>[</dark_gray><green>+</green><dark_gray>]</dark_gray> <aqua><player></aqua> <gray>Connected!</gray>"
            ).replace("<player>", player.getName());
            Bukkit.broadcast(MM.deserialize(joinMsg));
            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <gray>Vanish:</gray> <red>DISABLED</red>"
            ));
        } else {
            VANISHED.add(uuid);
            PREV_ALLOW_FLIGHT.put(uuid, player.getAllowFlight());
            player.setAllowFlight(true);
            player.setFlying(true);

            for (Entity entity : player.getNearbyEntities(64, 64, 64)) {
                if (entity instanceof Mob mob && player.equals(mob.getTarget())) {
                    mob.setTarget(null);
                }
            }

            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(player) && !other.hasPermission(PERM_SEE)) {
                    other.hidePlayer(plugin, player);
                }
            }
            if (plugin.getRankManager() != null) {
                plugin.getRankManager().applyToPlayer(player);
            }
            String leaveMsg = plugin.getConfig().getString(
                    "messages.leave",
                    "<dark_gray>[</dark_gray><red>-</red><dark_gray>]</dark_gray> <aqua><player></aqua> <gray>Disconnected!</gray>"
            ).replace("<player>", player.getName());
            Bukkit.broadcast(MM.deserialize(leaveMsg));
            player.sendActionBar(MM.deserialize("<yellow>You are currently vanished</yellow>"));
            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <gray>Vanish:</gray> <green>ENABLED</green>"
            ));
        }
        return true;
    }
}

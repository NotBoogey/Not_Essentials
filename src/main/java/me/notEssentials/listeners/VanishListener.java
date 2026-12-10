package me.notEssentials.listeners;

import me.notEssentials.NotEssentials;
import me.notEssentials.commands.VanishCommand;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.UUID;

public final class VanishListener implements Listener {

    private final NotEssentials plugin;

    public VanishListener(NotEssentials plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();
        if (!joined.hasPermission(VanishCommand.PERM_SEE)) {
            for (UUID vanishedId : VanishCommand.VANISHED) {
                Player vanished = Bukkit.getPlayer(vanishedId);
                if (vanished != null && vanished.isOnline()) {
                    joined.hidePlayer(plugin, vanished);
                }
            }
        }
        if (VanishCommand.VANISHED.contains(joined.getUniqueId())) {
            event.joinMessage(null);
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(joined) && !other.hasPermission(VanishCommand.PERM_SEE)) {
                    other.hidePlayer(plugin, joined);
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (VanishCommand.VANISHED.contains(event.getPlayer().getUniqueId())) {
            event.quitMessage(null);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player && VanishCommand.VANISHED.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && VanishCommand.VANISHED.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && VanishCommand.VANISHED.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSilentContainer(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if (!VanishCommand.VANISHED.contains(player.getUniqueId())) return;

        Block block = event.getClickedBlock();
        if (block != null && block.getState() instanceof Container container) {
            event.setCancelled(true);
            player.openInventory(container.getInventory());
        }
    }
}

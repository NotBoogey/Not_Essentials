package me.notEssentials.listeners;

import me.notEssentials.NotEssentials;
import me.notEssentials.commands.VanishCommand;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public final class VanishListener implements Listener {

    private final NotEssentials plugin;

    public VanishListener(NotEssentials plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joining = event.getPlayer();
        if (joining.hasPermission(VanishCommand.PERM_SEE)) return;

        for (UUID vanishedId : VanishCommand.VANISHED) {
            Player vanished = Bukkit.getPlayer(vanishedId);
            if (vanished != null && vanished.isOnline()) {
                joining.hidePlayer(plugin, vanished);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        VanishCommand.VANISHED.remove(event.getPlayer().getUniqueId());
    }
}

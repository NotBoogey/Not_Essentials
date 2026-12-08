package me.notEssentials.listeners;

import me.notEssentials.managers.TabManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class TabListener implements Listener {

    private final TabManager tabManager;

    public TabListener(TabManager tabManager) {
        this.tabManager = tabManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        tabManager.updatePlayer(event.getPlayer());
    }
}

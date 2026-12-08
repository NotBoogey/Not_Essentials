package me.notEssentials.listeners;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class JoinLeaveListener implements Listener {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private final NotEssentials plugin;

    public JoinLeaveListener(NotEssentials plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        String joinFormat = plugin.getConfig().getString("messages.join");
        if (joinFormat == null || joinFormat.isEmpty()) {
            event.joinMessage(null);
            return;
        }

        Player player = event.getPlayer();
        event.joinMessage(MINI_MESSAGE.deserialize(joinFormat, Placeholder.unparsed("player", player.getName())));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        String leaveFormat = plugin.getConfig().getString("messages.leave");
        if (leaveFormat == null || leaveFormat.isEmpty()) {
            event.quitMessage(null);
            return;
        }

        Player player = event.getPlayer();
        event.quitMessage(MINI_MESSAGE.deserialize(leaveFormat, Placeholder.unparsed("player", player.getName())));
    }
}

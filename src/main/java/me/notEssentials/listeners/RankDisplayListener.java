package me.notEssentials.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.notEssentials.managers.RankManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;

public final class RankDisplayListener implements Listener {

    private final Plugin plugin;
    private final RankManager rankManager;

    public RankDisplayListener(Plugin plugin, RankManager rankManager) {
        this.plugin = plugin;
        this.rankManager = rankManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        rankManager.applyToPlayer(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotion(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getModifiedType() == PotionEffectType.INVISIBILITY) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                RankManager.Rank rank = rankManager.getPlayerRank(player.getUniqueId());
                if (rank != null) rankManager.applyVisuals(player, rank);
            });
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        RankManager.Rank rank = rankManager.getPlayerRank(player.getUniqueId());
        if (rank == null) return;

        Component colorComp = RankManager.parseFormat(rank.getColor());
        Component prefixComp = RankManager.parseFormat(rank.getPrefix());
        Component suffixComp = RankManager.parseFormat(rank.getSuffix());

        event.renderer((source, sourceDisplayName, message, viewer) -> {
            Component out = Component.empty();
            if (rank.isShowChat() && !rank.getPrefix().isEmpty()) {
                out = out.append(prefixComp).append(Component.text(" "));
            }
            out = out.append(colorComp.append(Component.text(source.getName())));
            if (rank.isShowChat() && !rank.getSuffix().isEmpty()) {
                out = out.append(Component.text(" ")).append(suffixComp);
            }
            return out.append(Component.text(": "))
                    .append(message)
                    .decoration(TextDecoration.ITALIC, false);
        });
    }
}

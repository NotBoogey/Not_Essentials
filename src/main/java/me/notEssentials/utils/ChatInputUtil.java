package me.notEssentials.utils;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class ChatInputUtil implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final Map<UUID, Consumer<String>> pending = new ConcurrentHashMap<>();
    private final NotEssentials plugin;

    public ChatInputUtil(NotEssentials plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, String prompt, Consumer<String> callback) {
        pending.put(player.getUniqueId(), callback);
        player.sendMessage(MM.deserialize("<gold>» </gold><yellow>" + prompt + "</yellow> <gray>(type 'cancel' to abort)</gray>"));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        Consumer<String> callback = pending.remove(player.getUniqueId());
        if (callback == null) return;

        event.setCancelled(true);
        String input = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();

        if (input.equalsIgnoreCase("cancel")) {
            player.sendMessage(MM.deserialize("<red>Input cancelled.</red>"));
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> callback.accept(input));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pending.remove(event.getPlayer().getUniqueId());
    }
}

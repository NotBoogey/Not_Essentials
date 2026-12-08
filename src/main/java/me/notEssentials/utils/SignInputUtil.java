package me.notEssentials.utils;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public final class SignInputUtil implements Listener {

    private static final Map<UUID, PendingSign> PENDING = new HashMap<>();
    private final NotEssentials plugin;

    public SignInputUtil(NotEssentials plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, String promptLine2, String promptLine3, Consumer<String> callback) {
        PendingSign previous = PENDING.remove(player.getUniqueId());
        if (previous != null) {
            previous.location.getBlock().setBlockData(previous.originalData, false);
        }

        Location signLoc = player.getLocation().getBlock().getLocation();
        signLoc.setY(player.getWorld().getMinHeight());

        Block block = signLoc.getBlock();
        BlockData originalData = block.getBlockData().clone();

        block.setType(Material.OAK_SIGN, false);
        if (block.getState() instanceof Sign sign) {
            sign.getSide(Side.FRONT).line(0, Component.empty());
            sign.getSide(Side.FRONT).line(1, Component.text(promptLine2));
            sign.getSide(Side.FRONT).line(2, Component.text(promptLine3));
            sign.getSide(Side.FRONT).line(3, Component.empty());
            sign.update(true, false);

            PENDING.put(player.getUniqueId(), new PendingSign(signLoc, originalData, callback));
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    player.openSign(sign, Side.FRONT);
                }
            }, 2L);
        }
    }

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        Player player = event.getPlayer();
        PendingSign pending = PENDING.remove(player.getUniqueId());
        if (pending == null) return;

        event.setCancelled(true);
        String input = PlainTextComponentSerializer.plainText().serialize(event.line(0)).trim();

        Bukkit.getScheduler().runTask(plugin, () -> {
            pending.location.getBlock().setBlockData(pending.originalData, false);
            pending.callback.accept(input);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        PendingSign pending = PENDING.remove(event.getPlayer().getUniqueId());
        if (pending != null) {
            pending.location.getBlock().setBlockData(pending.originalData, false);
        }
    }

    private record PendingSign(Location location, BlockData originalData, Consumer<String> callback) {
    }
}

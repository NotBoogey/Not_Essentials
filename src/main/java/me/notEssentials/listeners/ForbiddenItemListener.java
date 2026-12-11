package me.notEssentials.listeners;

import me.notEssentials.utils.ForbiddenItemUtil;
import io.papermc.paper.event.player.PlayerPickBlockEvent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Listener that enforces the No Admin Abuse ("Forbidden") system with no bypasses.
 */
public class ForbiddenItemListener implements Listener {

    private static final NamespacedKey FORBIDDEN_BLOCKS_KEY = new NamespacedKey("notessentials", "forbidden_blocks");
    private final Plugin plugin;

    public ForbiddenItemListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickBlock(PlayerPickBlockEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != org.bukkit.GameMode.CREATIVE) return;
        int targetSlot = event.getTargetSlot();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (targetSlot >= 0 && targetSlot < player.getInventory().getSize()) {
                ItemStack item = player.getInventory().getItem(targetSlot);
                if (item != null && !item.getType().isAir()) {
                    ForbiddenItemUtil.markForbidden(item);
                }
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryCreative(InventoryCreativeEvent event) {
        ItemStack cursor = event.getCursor();
        if (cursor != null && !cursor.getType().isAir()) {
            ForbiddenItemUtil.markForbidden(cursor);
            event.setCursor(cursor);
        }
        ItemStack current = event.getCurrentItem();
        if (current != null && !current.getType().isAir()) {
            ForbiddenItemUtil.markForbidden(current);
            event.setCurrentItem(current);
        }
        if (event.getWhoClicked() instanceof Player player) {
            int slot = event.getSlot();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (slot >= 0 && slot < player.getInventory().getSize()) {
                    ItemStack slotItem = player.getInventory().getItem(slot);
                    if (slotItem != null && !slotItem.getType().isAir()) {
                        ForbiddenItemUtil.markForbidden(slotItem);
                    }
                }
                ItemStack onCursor = player.getItemOnCursor();
                if (!onCursor.getType().isAir()) {
                    ForbiddenItemUtil.markForbidden(onCursor);
                }
            });
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        if (isGiveCommand(event.getMessage())) {
            snapshotAndTagNewItems();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onServerCommand(ServerCommandEvent event) {
        if (isGiveCommand(event.getCommand())) {
            snapshotAndTagNewItems();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        for (ItemStack item : event.getInventory().getMatrix()) {
            if (ForbiddenItemUtil.isForbidden(item)) {
                ItemStack result = event.getInventory().getResult();
                if (result != null && !result.getType().isAir()) {
                    ForbiddenItemUtil.markForbidden(result);
                    event.getInventory().setResult(result);
                }
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        ItemStack result = event.getResult();
        if (result == null || result.getType().isAir()) {
            return;
        }
        for (ItemStack item : event.getInventory().getContents()) {
            if (item != null && !item.equals(result) && ForbiddenItemUtil.isForbidden(item)) {
                ForbiddenItemUtil.markForbidden(result);
                event.setResult(result);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (result == null || result.getType().isAir()) {
            return;
        }
        if (ForbiddenItemUtil.isForbidden(event.getInventory().getFirstItem())
                || ForbiddenItemUtil.isForbidden(event.getInventory().getSecondItem())) {
            ForbiddenItemUtil.markForbidden(result);
            event.setResult(result);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnaceSmelt(FurnaceSmeltEvent event) {
        if (ForbiddenItemUtil.isForbidden(event.getSource())) {
            ItemStack result = event.getResult();
            ForbiddenItemUtil.markForbidden(result);
            event.setResult(result);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!ForbiddenItemUtil.isForbidden(event.getItemInHand())) {
            return;
        }
        Block block = event.getBlockPlaced();
        Chunk chunk = block.getChunk();
        Set<String> coords = readBlockCoords(chunk);
        coords.add(coordKey(block));
        writeBlockCoords(chunk, coords);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockDropItem(BlockDropItemEvent event) {
        Block block = event.getBlock();
        Chunk chunk = block.getChunk();
        Set<String> coords = readBlockCoords(chunk);
        if (!coords.remove(coordKey(block))) {
            return;
        }
        writeBlockCoords(chunk, coords);
        for (Item itemEntity : event.getItems()) {
            ItemStack stack = itemEntity.getItemStack();
            ForbiddenItemUtil.markForbidden(stack);
            itemEntity.setItemStack(stack);
        }
    }

    private boolean isGiveCommand(String rawCommand) {
        if (rawCommand == null || rawCommand.isBlank()) {
            return false;
        }
        String trimmed = rawCommand.trim();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        String firstToken = trimmed.split("\\s+", 2)[0];
        int colonIdx = firstToken.indexOf(':');
        if (colonIdx >= 0) {
            firstToken = firstToken.substring(colonIdx + 1);
        }
        String cmd = firstToken.toLowerCase();
        return cmd.equals("give") || cmd.equals("item") || cmd.equals("i");
    }

    private void snapshotAndTagNewItems() {
        Map<UUID, ItemStack[]> snapshots = new HashMap<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemStack[] contents = player.getInventory().getContents();
            ItemStack[] copy = new ItemStack[contents.length];
            for (int i = 0; i < contents.length; i++) {
                copy[i] = contents[i] == null ? null : contents[i].clone();
            }
            snapshots.put(player.getUniqueId(), copy);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Map.Entry<UUID, ItemStack[]> entry : snapshots.entrySet()) {
                Player player = Bukkit.getPlayer(entry.getKey());
                if (player == null || !player.isOnline()) {
                    continue;
                }
                PlayerInventory inv = player.getInventory();
                ItemStack[] before = entry.getValue();
                int len = Math.min(before.length, inv.getSize());
                for (int i = 0; i < len; i++) {
                    ItemStack current = inv.getItem(i);
                    if (current == null || current.getType().isAir() || ForbiddenItemUtil.isForbidden(current)) {
                        continue;
                    }
                    ItemStack prev = before[i];
                    if (prev == null || prev.getType().isAir()
                            || !prev.isSimilar(current)
                            || current.getAmount() > prev.getAmount()) {
                        ForbiddenItemUtil.markForbidden(current);
                    }
                }
            }
        }, 1L);
    }

    private static String coordKey(Block block) {
        return block.getX() + "," + block.getY() + "," + block.getZ();
    }

    private static Set<String> readBlockCoords(Chunk chunk) {
        PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        String raw = pdc.get(FORBIDDEN_BLOCKS_KEY, PersistentDataType.STRING);
        if (raw == null || raw.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(Arrays.asList(raw.split(";")));
    }

    private static void writeBlockCoords(Chunk chunk, Set<String> coords) {
        PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        if (coords.isEmpty()) {
            pdc.remove(FORBIDDEN_BLOCKS_KEY);
        } else {
            pdc.set(FORBIDDEN_BLOCKS_KEY, PersistentDataType.STRING, String.join(";", coords));
        }
    }
}

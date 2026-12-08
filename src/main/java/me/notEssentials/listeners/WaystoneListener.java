package me.notEssentials.listeners;

import me.notEssentials.commands.WaystoneCommand;
import me.notEssentials.gui.WaystoneGUI;
import me.notEssentials.managers.WaystoneManager;
import me.notEssentials.utils.SignInputUtil;
import me.notEssentials.utils.WaystoneShrineBuilder;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.java.JavaPlugin;

public final class WaystoneListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final WaystoneManager waystoneManager;
    private final SignInputUtil signInputUtil;

    public WaystoneListener(WaystoneManager waystoneManager, SignInputUtil signInputUtil) {
        this.waystoneManager = waystoneManager;
        this.signInputUtil = signInputUtil;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        WaystoneManager.Waystone ws = waystoneManager.getWaystoneAt(clicked);
        if (ws == null) return;
        if (clicked.getY() != ws.getY() + 2) return;

        event.setCancelled(true);
        handleWaystoneUse(event.getPlayer(), ws);
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Interaction interaction)) return;
        if (!interaction.getScoreboardTags().contains("ne_waystone_pillar")) return;

        WaystoneManager.Waystone ws = waystoneManager.getWaystoneAt(
                interaction.getLocation().clone().add(0, -1, 0).getBlock()
        );
        if (ws == null) return;

        event.setCancelled(true);
        handleWaystoneUse(event.getPlayer(), ws);
    }

    private void handleWaystoneUse(Player player, WaystoneManager.Waystone ws) {
        if (!waystoneManager.isUnlocked(player, ws)) {
            waystoneManager.unlockWaystone(player, ws);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
            player.sendActionBar(
                    MM.deserialize("<yellow>Activated Waystone</yellow> : ")
                            .append(MM.deserialize(ws.getName()))
            );
            org.bukkit.plugin.Plugin plugin = JavaPlugin.getProvidingPlugin(WaystoneListener.class);
            Location center = new Location(ws.getBaseLocation().getWorld(), ws.getX() + 0.5, ws.getY() + 1.5, ws.getZ() + 0.5);
            new org.bukkit.scheduler.BukkitRunnable() {
                int tick = 0;
                @Override
                public void run() {
                    if (!player.isOnline() || tick >= 16) {
                        if (player.isOnline()) {
                            WaystoneShrineBuilder.updateVisibilityForPlayer(plugin, player, waystoneManager);
                            player.spawnParticle(org.bukkit.Particle.SOUL_FIRE_FLAME, center.clone().add(0, 0.5, 0), 16, 0.25, 0.35, 0.25, 0.02);
                        }
                        cancel();
                        return;
                    }
                    double angle = tick * 0.6;
                    double yOff = (tick / 16.0) * 1.1;
                    player.spawnParticle(
                            org.bukkit.Particle.END_ROD,
                            center.clone().add(Math.cos(angle) * 0.45, yOff, Math.sin(angle) * 0.45),
                            2, 0.02, 0.02, 0.02, 0.0
                    );
                    tick += 2;
                }
            }.runTaskTimer(plugin, 0L, 2L);
        } else {
            WaystoneGUI.openWarpMenu(player, waystoneManager, ws);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        WaystoneShrineBuilder.updateVisibilityForPlayer(
                JavaPlugin.getProvidingPlugin(WaystoneListener.class),
                event.getPlayer(),
                waystoneManager
        );
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof WaystoneGUI.AdminListHolder adminHolder) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot < 0 || slot >= adminHolder.getIds().size()) return;

            WaystoneManager.Waystone ws = waystoneManager.getById(adminHolder.getIds().get(slot));
            if (ws != null) {
                WaystoneGUI.openManageMenu(player, ws);
            }
        } else if (holder instanceof WaystoneGUI.ManageHolder manageHolder) {
            event.setCancelled(true);
            WaystoneManager.Waystone ws = waystoneManager.getById(manageHolder.getWaystoneId());
            if (ws == null) {
                player.closeInventory();
                return;
            }

            switch (event.getRawSlot()) {
                case WaystoneGUI.MANAGE_RENAME -> {
                    player.closeInventory();
                    signInputUtil.open(player, "^^^^^^^^^^", "Enter New Name", input -> {
                        if (!input.isEmpty()) {
                            waystoneManager.renameWaystone(ws.getId(), input);
                            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.2f);
                            player.sendMessage(MM.deserialize("<green>Waystone renamed to </green><aqua>" + input + "</aqua>"));
                        }
                        WaystoneGUI.openManageMenu(player, ws);
                    });
                }
                case WaystoneGUI.MANAGE_TELEPORT -> {
                    Location tpLoc = ws.getTeleportLocation();
                    if (tpLoc != null) {
                        player.closeInventory();
                        player.teleport(tpLoc);
                    }
                }
                case WaystoneGUI.MANAGE_RELOCATE -> {
                    waystoneManager.relocateWaystone(ws.getId(), player.getLocation().getBlock().getLocation());
                    player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
                    player.sendMessage(MM.deserialize("<green>Waystone relocated to your position.</green>"));
                    WaystoneGUI.openManageMenu(player, ws);
                }
                case WaystoneGUI.MANAGE_DELETE -> {
                    waystoneManager.deleteWaystone(ws.getId());
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_DESTROY, 1.0f, 1.0f);
                    player.sendMessage(MM.deserialize("<red>Waystone deleted.</red>"));
                    WaystoneGUI.openAdminList(player, waystoneManager);
                }
                case WaystoneGUI.MANAGE_BACK -> WaystoneGUI.openAdminList(player, waystoneManager);
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (waystoneManager.isProtectedBlock(event.getBlock())
                && !event.getPlayer().hasPermission(WaystoneCommand.PERM_ADMIN)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(waystoneManager::isProtectedBlock);
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(waystoneManager::isProtectedBlock);
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(waystoneManager::isProtectedBlock)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(waystoneManager::isProtectedBlock)) {
            event.setCancelled(true);
        }
    }
}

package me.notEssentials.listeners;

import me.notEssentials.gui.PlayerInventoryGUI;
import me.notEssentials.gui.PlayerProfileGUI;
import me.notEssentials.utils.OfflinePlayerData;
import me.notEssentials.utils.ChatInputUtil;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

public final class PlayerViewListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ChatInputUtil chatInputUtil;

    public PlayerViewListener(ChatInputUtil chatInputUtil) {
        this.chatInputUtil = chatInputUtil;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player viewer)) return;

        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof PlayerProfileGUI.ProfileHolder profileHolder) {
            event.setCancelled(true);

            UUID targetUuid = profileHolder.getTargetUuid();
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
            Player onlineTarget = target.isOnline() ? target.getPlayer() : null;

            int slot = event.getRawSlot();
            switch (slot) {
                case PlayerProfileGUI.SLOT_INVENTORY -> PlayerInventoryGUI.openInventory(viewer, target);
                case PlayerProfileGUI.SLOT_ENDERCHEST -> PlayerInventoryGUI.openEnderChest(viewer, target);
                case PlayerProfileGUI.SLOT_XP -> {
                    viewer.closeInventory();
                    chatInputUtil.open(viewer, "Enter XP Level", input -> {
                        try {
                            int level = Math.max(0, Integer.parseInt(input));
                            if (onlineTarget != null) {
                                onlineTarget.setLevel(level);
                            } else {
                                OfflinePlayerData.setXpLevel(targetUuid, level);
                            }
                        } catch (NumberFormatException e) {
                            viewer.sendMessage(MM.deserialize("<red>Invalid number! Please enter a valid XP level.</red>"));
                        }
                        PlayerProfileGUI.open(viewer, Bukkit.getOfflinePlayer(targetUuid));
                    });
                }
                case PlayerProfileGUI.SLOT_HEALTH -> {
                    if (onlineTarget != null) {
                        if (event.getClick() == ClickType.RIGHT) {
                            AttributeInstance maxAttr = onlineTarget.getAttribute(Attribute.MAX_HEALTH);
                            double maxHealth = maxAttr != null ? maxAttr.getValue() : 20.0;
                            onlineTarget.setHealth(maxHealth);
                        } else if (event.getClick() == ClickType.LEFT) {
                            onlineTarget.setHealth(Math.min(2.0, onlineTarget.getHealth()));
                        }
                    } else {
                        if (event.getClick() == ClickType.RIGHT) {
                            OfflinePlayerData.setHealth(targetUuid, 20.0f);
                        } else if (event.getClick() == ClickType.LEFT) {
                            OfflinePlayerData.setHealth(targetUuid, 2.0f);
                        }
                    }
                    PlayerProfileGUI.open(viewer, target);
                }
                case PlayerProfileGUI.SLOT_FOOD -> {
                    if (onlineTarget != null) {
                        if (event.getClick() == ClickType.RIGHT) {
                            onlineTarget.setFoodLevel(20);
                            onlineTarget.setSaturation(5.0f);
                        } else if (event.getClick() == ClickType.LEFT) {
                            onlineTarget.setFoodLevel(0);
                            onlineTarget.setSaturation(0.0f);
                        }
                    } else {
                        if (event.getClick() == ClickType.RIGHT) {
                            OfflinePlayerData.setFood(targetUuid, 20, 5.0f);
                        } else if (event.getClick() == ClickType.LEFT) {
                            OfflinePlayerData.setFood(targetUuid, 0, 0.0f);
                        }
                    }
                    PlayerProfileGUI.open(viewer, target);
                }
                case PlayerProfileGUI.SLOT_GAMEMODE -> {
                    GameMode current = onlineTarget != null
                            ? onlineTarget.getGameMode()
                            : OfflinePlayerData.getGameMode(targetUuid);
                    GameMode next = switch (current) {
                        case SURVIVAL -> GameMode.CREATIVE;
                        case CREATIVE -> GameMode.ADVENTURE;
                        case ADVENTURE -> GameMode.SPECTATOR;
                        case SPECTATOR -> GameMode.SURVIVAL;
                    };
                    if (onlineTarget != null) {
                        onlineTarget.setGameMode(next);
                    } else {
                        OfflinePlayerData.setGameMode(targetUuid, next);
                    }
                    PlayerProfileGUI.open(viewer, target);
                }
                case PlayerProfileGUI.SLOT_CLOSE -> viewer.closeInventory();
                default -> {
                    // Head, Location, Stats, and filler panes are unclickable
                }
            }
        } else if (holder instanceof PlayerInventoryGUI.TargetInvHolder invHolder) {
            int rawSlot = event.getRawSlot();
            if (rawSlot >= 41 && rawSlot <= 52) {
                event.setCancelled(true);
            } else if (rawSlot == PlayerInventoryGUI.SLOT_BACK) {
                event.setCancelled(true);
                OfflinePlayer target = Bukkit.getOfflinePlayer(invHolder.getTargetUuid());
                PlayerInventoryGUI.syncInventoryToTarget(event.getInventory(), target);
                PlayerProfileGUI.open(viewer, target);
            }
        } else if (holder instanceof PlayerInventoryGUI.TargetEnderHolder enderHolder) {
            int rawSlot = event.getRawSlot();
            if (rawSlot >= 27 && rawSlot <= 34) {
                event.setCancelled(true);
            } else if (rawSlot == PlayerInventoryGUI.SLOT_ENDER_BACK) {
                event.setCancelled(true);
                OfflinePlayer target = Bukkit.getOfflinePlayer(enderHolder.getTargetUuid());
                PlayerInventoryGUI.syncEnderChestToTarget(event.getInventory(), target);
                PlayerProfileGUI.open(viewer, target);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof PlayerInventoryGUI.TargetInvHolder invHolder) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(invHolder.getTargetUuid());
            PlayerInventoryGUI.syncInventoryToTarget(event.getInventory(), target);
        } else if (holder instanceof PlayerInventoryGUI.TargetEnderHolder enderHolder) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(enderHolder.getTargetUuid());
            PlayerInventoryGUI.syncEnderChestToTarget(event.getInventory(), target);
        }
    }
}

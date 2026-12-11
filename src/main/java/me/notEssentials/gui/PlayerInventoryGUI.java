package me.notEssentials.gui;

import me.notEssentials.utils.OfflinePlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public final class PlayerInventoryGUI {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static Component clean(String mm) {
        return MM.deserialize("<!italic>" + mm).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, false);
    }
    public static final int SLOT_BACK = 53;
    public static final int SLOT_ENDER_BACK = 35;

    private PlayerInventoryGUI() {
    }

    public static void openInventory(Player viewer, OfflinePlayer target) {
        String name = target.getName() != null ? target.getName() : "Unknown";
        TargetInvHolder holder = new TargetInvHolder(target.getUniqueId());
        Inventory gui = Bukkit.createInventory(holder, 54, clean("<gradient:#00D4FF:#007BFF>" + name + "</gradient><gray>'s Inventory</gray>"));

        if (target.isOnline() && target.getPlayer() != null) {
            PlayerInventory targetInv = target.getPlayer().getInventory();
            for (int i = 0; i < 36; i++) {
                gui.setItem(i, targetInv.getItem(i));
            }
            ItemStack[] armor = targetInv.getArmorContents();
            for (int i = 0; i < 4; i++) {
                gui.setItem(36 + i, armor[i]);
            }
            gui.setItem(40, targetInv.getItemInOffHand());
        } else {
            ItemStack[] contents = OfflinePlayerData.getMainInventory(target.getUniqueId());
            for (int i = 0; i < 41; i++) {
                gui.setItem(i, contents[i]);
            }
        }

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(clean(" "));
        filler.setItemMeta(fillerMeta);
        for (int i = 41; i < 53; i++) {
            gui.setItem(i, filler);
        }

        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.displayName(clean("<yellow>« Back to Profile</yellow>"));
        back.setItemMeta(backMeta);
        gui.setItem(SLOT_BACK, back);

        viewer.openInventory(gui);
    }

    public static void openEnderChest(Player viewer, OfflinePlayer target) {
        String name = target.getName() != null ? target.getName() : "Unknown";
        TargetEnderHolder holder = new TargetEnderHolder(target.getUniqueId());
        Inventory gui = Bukkit.createInventory(holder, 36, clean("<light_purple>" + name + "</light_purple><gray>'s Ender Chest</gray>"));

        ItemStack[] contents = (target.isOnline() && target.getPlayer() != null)
                ? target.getPlayer().getEnderChest().getContents()
                : OfflinePlayerData.getEnderChest(target.getUniqueId());
        for (int i = 0; i < 27 && i < contents.length; i++) {
            gui.setItem(i, contents[i]);
        }

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(clean(" "));
        filler.setItemMeta(fillerMeta);
        for (int i = 27; i < 35; i++) {
            gui.setItem(i, filler);
        }

        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.displayName(clean("<yellow>« Back to Profile</yellow>"));
        back.setItemMeta(backMeta);
        gui.setItem(SLOT_ENDER_BACK, back);

        viewer.openInventory(gui);
    }

    public static void syncInventoryToTarget(Inventory gui, OfflinePlayer target) {
        if (target.isOnline() && target.getPlayer() != null) {
            PlayerInventory targetInv = target.getPlayer().getInventory();
            for (int i = 0; i < 36; i++) {
                targetInv.setItem(i, gui.getItem(i));
            }
            ItemStack[] armor = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                armor[i] = gui.getItem(36 + i);
            }
            targetInv.setArmorContents(armor);
            targetInv.setItemInOffHand(gui.getItem(40));
        } else {
            ItemStack[] contents = new ItemStack[41];
            for (int i = 0; i < 41; i++) {
                contents[i] = gui.getItem(i);
            }
            OfflinePlayerData.setMainInventory(target.getUniqueId(), contents);
        }
    }

    public static void syncEnderChestToTarget(Inventory gui, OfflinePlayer target) {
        ItemStack[] contents = new ItemStack[27];
        for (int i = 0; i < 27; i++) {
            contents[i] = gui.getItem(i);
        }
        if (target.isOnline() && target.getPlayer() != null) {
            target.getPlayer().getEnderChest().setContents(contents);
        } else {
            OfflinePlayerData.setEnderChest(target.getUniqueId(), contents);
        }
    }

    public static final class TargetInvHolder implements InventoryHolder {
        private final UUID targetUuid;

        public TargetInvHolder(UUID targetUuid) {
            this.targetUuid = targetUuid;
        }

        public UUID getTargetUuid() {
            return targetUuid;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static final class TargetEnderHolder implements InventoryHolder {
        private final UUID targetUuid;

        public TargetEnderHolder(UUID targetUuid) {
            this.targetUuid = targetUuid;
        }

        public UUID getTargetUuid() {
            return targetUuid;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}

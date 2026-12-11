package me.notEssentials.gui;

import me.notEssentials.utils.OfflinePlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public final class PlayerProfileGUI {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static Component clean(String mm) {
        return MM.deserialize("<!italic>" + mm).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, false);
    }
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public static final int SLOT_HEAD = 13;
    public static final int SLOT_INVENTORY = 19;
    public static final int SLOT_ENDERCHEST = 21;
    public static final int SLOT_LOCATION = 23;
    public static final int SLOT_XP = 25;
    public static final int SLOT_HEALTH = 28;
    public static final int SLOT_FOOD = 30;
    public static final int SLOT_GAMEMODE = 32;
    public static final int SLOT_STATS = 34;
    public static final int SLOT_CLOSE = 49;

    private PlayerProfileGUI() {
    }

    public static void open(Player viewer, OfflinePlayer target) {
        String name = target.getName() != null ? target.getName() : "Unknown";
        boolean online = target.isOnline() && target.getPlayer() != null;
        Player onlinePlayer = online ? target.getPlayer() : null;

        ProfileHolder holder = new ProfileHolder(target.getUniqueId());
        Inventory gui = Bukkit.createInventory(
                holder,
                54,
                clean("<gradient:#00D4FF:#007BFF>" + name + "</gradient><gray>'s Profile</gray>")
        );

        // Player Head (unclickable)
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        skullMeta.setOwningPlayer(target);
        skullMeta.displayName(clean("<gradient:#00D4FF:#007BFF>" + name + "</gradient>"));
        String statusLine = online
                ? "<gray>Status: </gray><green>● Online</green>"
                : "<gray>Status: </gray><red>● Offline</red>";
        String lastSeenLine = online
                ? "<gray>Server: </gray><aqua>Active Session</aqua>"
                : "<gray>Last Seen: </gray><white>" + DATE_FORMAT.format(new Date(target.getLastSeen())) + "</white>";
        skullMeta.lore(List.of(
                clean("<dark_gray>───────────────</dark_gray>"),
                clean(statusLine),
                clean(lastSeenLine),
                clean("<dark_gray>───────────────</dark_gray>")
        ));
        head.setItemMeta(skullMeta);
        gui.setItem(SLOT_HEAD, head);

        // 1. Inventory
        gui.setItem(SLOT_INVENTORY, createItem(
                Material.CHEST,
                "<gold>┃ Player Inventory</gold>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>Inspect and edit </gray><white>" + name + "</white><gray>'s</gray>",
                        "<gray>main inventory, armor, and offhand.</gray>",
                        "",
                        "<aqua>» Click to open</aqua>"
                )
        ));

        // 2. Ender Chest
        gui.setItem(SLOT_ENDERCHEST, createItem(
                Material.ENDER_CHEST,
                "<light_purple>┃ Ender Chest</light_purple>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>Inspect and edit </gray><white>" + name + "</white><gray>'s</gray>",
                        "<gray>ender chest storage.</gray>",
                        "",
                        "<aqua>» Click to open</aqua>"
                )
        ));

        // 3. Location (distinct info box for Online vs Offline)
        if (online) {
            Location loc = onlinePlayer.getLocation();
            gui.setItem(SLOT_LOCATION, createItem(
                    Material.COMPASS,
                    "<aqua>┃ Player Location</aqua>",
                    List.of(
                            "<dark_gray>───────────────</dark_gray>",
                            "<gray>World: </gray><white>" + formatWorldName(loc.getWorld()) + "</white>",
                            "<gray>Coordinates: </gray><aqua>" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "</aqua>",
                            "<dark_gray>───────────────</dark_gray>"
                    )
            ));
        } else {
            String lastLoc = OfflinePlayerData.getLastLocationText(target.getUniqueId());
            gui.setItem(SLOT_LOCATION, createItem(
                    Material.RECOVERY_COMPASS,
                    "<red>┃ Last Location (Offline)</red>",
                    List.of(
                            "<dark_gray>───────────────</dark_gray>",
                            "<gray>Status: </gray><red>Offline</red>",
                            "<gray>Last Pos: </gray>" + lastLoc,
                            "<dark_gray>───────────────</dark_gray>"
                    )
            ));
        }

        // 4. XP Level
        int xpLevel = online ? onlinePlayer.getLevel() : OfflinePlayerData.getXpLevel(target.getUniqueId());
        gui.setItem(SLOT_XP, createItem(
                Material.EXPERIENCE_BOTTLE,
                "<green>┃ Player XP</green>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>Level: </gray><white>" + xpLevel + "</white>",
                        "",
                        "<aqua>» Click to set XP level</aqua>"
                )
        ));

        // 5. Health
        double health;
        double maxHealth = 20.0;
        if (online) {
            AttributeInstance maxHealthAttr = onlinePlayer.getAttribute(Attribute.MAX_HEALTH);
            maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : 20.0;
            health = onlinePlayer.getHealth();
        } else {
            health = OfflinePlayerData.getHealth(target.getUniqueId());
        }
        gui.setItem(SLOT_HEALTH, createItem(
                Material.GOLDEN_APPLE,
                "<red>┃ Player Health</red>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>Health: </gray><white>" + String.format("%.1f", health) + " / " + String.format("%.1f", maxHealth) + " HP</white>",
                        "",
                        "<green>» Right-Click:</green> <gray>Heal to full</gray>",
                        "<red>» Left-Click:</red> <gray>Set to 1 heart</gray>"
                )
        ));

        // 5. Food
        int food = online ? onlinePlayer.getFoodLevel() : OfflinePlayerData.getFood(target.getUniqueId());
        gui.setItem(SLOT_FOOD, createItem(
                Material.COOKED_BEEF,
                "<gold>┃ Player Food</gold>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>Hunger: </gray><white>" + food + " / 20</white>",
                        "",
                        "<green>» Right-Click:</green> <gray>Fill hunger</gray>",
                        "<red>» Left-Click:</red> <gray>Starve</gray>"
                )
        ));

        // 6. Gamemode
        GameMode gm = online ? onlinePlayer.getGameMode() : OfflinePlayerData.getGameMode(target.getUniqueId());
        gui.setItem(SLOT_GAMEMODE, createItem(
                Material.NETHER_STAR,
                "<yellow>┃ Gamemode</yellow>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>Current: </gray><aqua>" + gm.name() + "</aqua>",
                        "<gray>Info: </gray><white>" + getGameModeDescription(gm) + "</white>",
                        "",
                        "<aqua>» Click to cycle gamemode</aqua>"
                )
        ));

        // 7. Stats (works for both online & offline!)
        int blocksMined = getTotalBlockStat(target, Statistic.MINE_BLOCK);
        int itemsUsed = getTotalBlockStat(target, Statistic.USE_ITEM);
        int deaths = target.getStatistic(Statistic.DEATHS);
        int mobKills = target.getStatistic(Statistic.MOB_KILLS);
        int playerKills = target.getStatistic(Statistic.PLAYER_KILLS);

        gui.setItem(SLOT_STATS, createItem(
                Material.BOOK,
                "<green>┃ Player Stats</green>",
                List.of(
                        "<dark_gray>───────────────</dark_gray>",
                        "<gray>• Blocks Mined: </gray><white>" + blocksMined + "</white>",
                        "<gray>• Blocks Placed: </gray><white>" + itemsUsed + "</white>",
                        "<gray>• Deaths: </gray><white>" + deaths + "</white>",
                        "<gray>• Mob Kills: </gray><white>" + mobKills + "</white>",
                        "<gray>• Player Kills: </gray><white>" + playerKills + "</white>",
                        "<dark_gray>───────────────</dark_gray>"
                )
        ));

        // Close button
        gui.setItem(SLOT_CLOSE, createItem(
                Material.BARRIER,
                "<red>Close</red>",
                List.of("<gray>Click to close this menu</gray>")
        ));

        viewer.openInventory(gui);
    }

    private static String getGameModeDescription(GameMode gm) {
        return switch (gm) {
            case SURVIVAL -> "Standard survival gameplay";
            case CREATIVE -> "Unlimited resources & flight";
            case ADVENTURE -> "Cannot break/place blocks";
            case SPECTATOR -> "Invisible & noclip";
        };
    }

    private static String formatWorldName(World world) {
        if (world == null) return "Unknown";
        return switch (world.getEnvironment()) {
            case NORMAL -> "Overworld";
            case NETHER -> "Nether";
            case THE_END -> "The End";
            default -> world.getName();
        };
    }

    private static int getTotalBlockStat(OfflinePlayer player, Statistic stat) {
        int total = 0;
        for (Material mat : Material.values()) {
            if (mat.isBlock()) {
                try {
                    total += player.getStatistic(stat, mat);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return total;
    }

    private static ItemStack createItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(clean(name));
        if (!loreLines.isEmpty()) {
            List<Component> lore = loreLines.stream().map(PlayerProfileGUI::clean).toList();
            meta.lore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static final class ProfileHolder implements InventoryHolder {
        private final UUID targetUuid;

        public ProfileHolder(UUID targetUuid) {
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

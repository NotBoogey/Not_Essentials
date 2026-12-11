package me.notEssentials.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import me.notEssentials.managers.WaystoneManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class WaystoneGUI {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static final int MANAGE_RENAME = 10;
    public static final int MANAGE_TELEPORT = 12;
    public static final int MANAGE_RELOCATE = 14;
    public static final int MANAGE_DELETE = 16;
    public static final int MANAGE_BACK = 22;

    private WaystoneGUI() {
    }

    public static void openWarpMenu(Player player, WaystoneManager manager, WaystoneManager.Waystone currentWaystone) {
        List<WaystoneManager.Waystone> unlocked = manager.getUnlockedWaystones(player);
        List<ActionButton> buttons = new ArrayList<>();

        for (WaystoneManager.Waystone ws : unlocked) {
            if (currentWaystone != null && ws.getId().equals(currentWaystone.getId())) {
                continue;
            }
            Component nameComp = MM.deserialize(ws.getName())
                    .decoration(TextDecoration.BOLD, false)
                    .decoration(TextDecoration.ITALIC, false);
            String plainName = PlainTextComponentSerializer.plainText().serialize(nameComp);
            String distanceText;
            if (currentWaystone != null) {
                if (currentWaystone.getWorldName().equals(ws.getWorldName())) {
                    double dx = ws.getX() - currentWaystone.getX();
                    double dy = ws.getY() - currentWaystone.getY();
                    double dz = ws.getZ() - currentWaystone.getZ();
                    long meters = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                    distanceText = meters + "m";
                } else {
                    distanceText = ws.getWorldName();
                }
            } else if (player.getWorld().getName().equals(ws.getWorldName())) {
                Location pLoc = player.getLocation();
                double dx = ws.getX() - pLoc.getX();
                double dy = ws.getY() - pLoc.getY();
                double dz = ws.getZ() - pLoc.getZ();
                long meters = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                distanceText = meters + "m";
            } else {
                distanceText = ws.getWorldName();
            }

            int rightPad = Math.max(2, 16 - (plainName.length() / 2) - distanceText.length());
            int leftPad = distanceText.length() + rightPad;
            Component label = Component.text(" ".repeat(leftPad))
                    .append(nameComp)
                    .append(MM.deserialize(" ".repeat(rightPad) + "<gray>" + distanceText + "</gray>"));
            Component tooltip = MM.deserialize(
                    "<gray>World: </gray><white>" + ws.getWorldName() + "</white>\n"
                            + "<gray>Location: </gray><aqua>" + ws.getX() + ", " + ws.getY() + ", " + ws.getZ() + "</aqua>\n"
                            + "<green>Click to teleport</green>"
            );
            buttons.add(ActionButton.builder(label)
                    .tooltip(tooltip)
                    .width(200)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof Player target) {
                            Location tpLoc = ws.getTeleportLocation();
                            if (tpLoc != null) {
                                target.teleport(tpLoc);
                                target.playSound(tpLoc, Sound.BLOCK_PORTAL_TRAVEL, 1.0f, 1.0f);
                            }
                        }
                    }, ClickCallback.Options.builder().uses(1).build()))
                    .build());
        }

        Component title = Component.text("Select your destination");

        Component body = currentWaystone != null
                ? MM.deserialize("<yellow>Current Location: </yellow>")
                        .append(MM.deserialize(currentWaystone.getName())
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false))
                : MM.deserialize("<yellow>Current Location: </yellow><gray>Unknown</gray>");

        ActionButton closeButton = ActionButton.builder(MM.deserialize("<red>Close</red>"))
                .width(200)
                .build();

        DialogType dialogType = buttons.isEmpty()
                ? DialogType.notice(closeButton)
                : DialogType.multiAction(buttons).columns(1).exitAction(closeButton).build();

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title)
                        .body(List.of(
                                DialogBody.plainMessage(body)
                        ))
                        .build())
                .type(dialogType)
        );

        player.showDialog(dialog);
    }

    private static String toSmallCapsMiniMessage(String input) {
        StringBuilder sb = new StringBuilder(input.length());
        boolean inTag = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '<') {
                inTag = true;
                sb.append(c);
            } else if (c == '>' && inTag) {
                inTag = false;
                sb.append(c);
            } else if (inTag) {
                sb.append(c);
            } else {
                sb.append(switch (Character.toLowerCase(c)) {
                    case 'a' -> 'ᴀ';
                    case 'b' -> 'ʙ';
                    case 'c' -> 'ᴄ';
                    case 'd' -> 'ᴅ';
                    case 'e' -> 'ᴇ';
                    case 'f' -> 'ꜰ';
                    case 'g' -> 'ɢ';
                    case 'h' -> 'ʜ';
                    case 'i' -> 'ɪ';
                    case 'j' -> 'ᴊ';
                    case 'k' -> 'ᴋ';
                    case 'l' -> 'ʟ';
                    case 'm' -> 'ᴍ';
                    case 'n' -> 'ɴ';
                    case 'o' -> 'ᴏ';
                    case 'p' -> 'ᴘ';
                    case 'q' -> 'ǫ';
                    case 'r' -> 'ʀ';
                    case 's' -> 'ꜱ';
                    case 't' -> 'ᴛ';
                    case 'u' -> 'ᴜ';
                    case 'v' -> 'ᴠ';
                    case 'w' -> 'ᴡ';
                    case 'x' -> 'x';
                    case 'y' -> 'ʏ';
                    case 'z' -> 'ᴢ';
                    default -> c;
                });
            }
        }
        return sb.toString();
    }

    public static void openAdminList(Player player, WaystoneManager manager) {
        List<String> ids = new ArrayList<>();
        Inventory gui = Bukkit.createInventory(
                new AdminListHolder(ids),
                54,
                MM.deserialize("<gradient:#00D4FF:#007BFF>All Waystones</gradient> <gray>(Admin)</gray>")
        );

        int slot = 0;
        for (WaystoneManager.Waystone ws : manager.getAllWaystones()) {
            if (slot >= 54) break;
            ids.add(ws.getId());
            gui.setItem(slot++, createItem(
                    Material.LODESTONE,
                    "<aqua>┃ " + ws.getName() + "</aqua>",
                    List.of(
                            "<dark_gray>───────────────</dark_gray>",
                            "<gray>ID: </gray><white>" + ws.getId() + "</white>",
                            "<gray>World: </gray><white>" + ws.getWorldName() + "</white>",
                            "<gray>Location: </gray><aqua>" + ws.getX() + ", " + ws.getY() + ", " + ws.getZ() + "</aqua>",
                            "",
                            "<yellow>» Click to manage</yellow>"
                    )
            ));
        }

        player.openInventory(gui);
    }

    public static void openManageMenu(Player player, WaystoneManager.Waystone ws) {
        Inventory gui = Bukkit.createInventory(
                new ManageHolder(ws.getId()),
                27,
                MM.deserialize("<gray>Manage:</gray> <aqua>" + ws.getName() + "</aqua>")
        );

        gui.setItem(MANAGE_RENAME, createItem(
                Material.NAME_TAG,
                "<yellow>┃ Edit Name</yellow>",
                List.of("<gray>Current: </gray><white>" + ws.getName() + "</white>", "", "<aqua>» Click to rename</aqua>")
        ));

        gui.setItem(MANAGE_TELEPORT, createItem(
                Material.ENDER_PEARL,
                "<green>┃ Teleport Here</green>",
                List.of("<gray>Location: </gray><aqua>" + ws.getX() + ", " + ws.getY() + ", " + ws.getZ() + "</aqua>", "", "<aqua>» Click to teleport</aqua>")
        ));

        gui.setItem(MANAGE_RELOCATE, createItem(
                Material.COMPASS,
                "<gold>┃ Change Location</gold>",
                List.of("<gray>Moves this Waystone to</gray>", "<gray>your current location.</gray>", "", "<aqua>» Click to relocate</aqua>")
        ));

        gui.setItem(MANAGE_DELETE, createItem(
                Material.BARRIER,
                "<red>┃ Delete Waystone</red>",
                List.of("<gray>Removes the Waystone</gray>", "<gray>and its shrine permanently.</gray>", "", "<red>» Click to delete</red>")
        ));

        gui.setItem(MANAGE_BACK, createItem(
                Material.ARROW,
                "<yellow>« Back to List</yellow>",
                List.of()
        ));

        player.openInventory(gui);
    }

    private static Component clean(String mm) {
        return MM.deserialize("<!italic>" + mm).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, false);
    }

    private static ItemStack createItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(clean(name));
        if (!loreLines.isEmpty()) {
            List<Component> lore = loreLines.stream().map(WaystoneGUI::clean).toList();
            meta.lore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static final class AdminListHolder implements InventoryHolder {
        private final List<String> ids;
        public AdminListHolder(List<String> ids) { this.ids = ids; }
        public List<String> getIds() { return ids; }
        @Override public Inventory getInventory() { return null; }
    }

    public static final class ManageHolder implements InventoryHolder {
        private final String waystoneId;
        public ManageHolder(String waystoneId) { this.waystoneId = waystoneId; }
        public String getWaystoneId() { return waystoneId; }
        @Override public Inventory getInventory() { return null; }
    }
}

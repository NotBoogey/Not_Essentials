package me.notEssentials.gui;

import me.notEssentials.managers.RankManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class RankGUI {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public enum MenuType {
        RANK_LIST,
        RANK_EDITOR,
        VISIBILITY,
        PERMISSIONS
    }

    public static final class RankHolder implements InventoryHolder {
        private final MenuType type;

        public RankHolder(MenuType type) {
            this.type = type;
        }

        public MenuType getType() {
            return type;
        }

        @Override
        public @NotNull Inventory getInventory() {
            return Bukkit.createInventory(this, 9);
        }
    }

    private RankGUI() {}

    public static void openRankList(Player player, RankManager rankManager) {
        Inventory inv = Bukkit.createInventory(
                new RankHolder(MenuType.RANK_LIST),
                54,
                mm("<aqua>Ranks</aqua> <dark_gray>|</dark_gray> <gray>Management</gray>")
        );

        List<RankManager.Rank> ranks = rankManager.getAllRanksSorted();
        int max = Math.min(45, ranks.size());
        for (int i = 0; i < max; i++) {
            RankManager.Rank r = ranks.get(i);
            Component displayName = RankManager.parseFormat(r.getColor() + r.getName())
                    .decoration(TextDecoration.ITALIC, false);
            List<Component> lore = new ArrayList<>();
            lore.add(mm("<gray>ID: </gray><white>" + r.getId() + "</white>"));
            lore.add(mm("<gray>Weight: </gray><white>" + r.getWeight() + "</white>"));
            lore.add(mm("<gray>Prefix: </gray>").append(
                    r.getPrefix().isEmpty() ? mm("<dark_gray>None</dark_gray>") : RankManager.parseFormat(r.getPrefix())));
            lore.add(mm("<gray>Suffix: </gray>").append(
                    r.getSuffix().isEmpty() ? mm("<dark_gray>None</dark_gray>") : RankManager.parseFormat(r.getSuffix())));
            lore.add(mm("<gray>Default: </gray>" + (r.isDefault() ? "<green>Yes</green>" : "<red>No</red>")));
            lore.add(mm("<gray>Permissions: </gray><white>" + r.getPermissions().size() + "</white>"));
            lore.add(Component.empty());
            lore.add(mm("<yellow>Click to edit</yellow>"));

            inv.setItem(i, makeItem(r.isDefault() ? Material.NETHER_STAR : Material.NAME_TAG, displayName, lore));
        }

        ItemStack filler = makeItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "), List.of());
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, filler);
        }

        inv.setItem(49, makeItem(
                Material.BARRIER,
                mm("<red>Close</red>"),
                List.of(mm("<gray>Click to close</gray>"))
        ));

        player.openInventory(inv);
    }

    public static void openRankEditor(Player player, RankManager.Rank draft, boolean isCreating) {
        Inventory inv = Bukkit.createInventory(
                new RankHolder(MenuType.RANK_EDITOR),
                54,
                mm("<aqua>Rank Editor</aqua> <dark_gray>|</dark_gray> <white>" + draft.getName() + "</white>")
        );

        ItemStack filler = makeItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "), List.of());
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, filler);
        }

        inv.setItem(10, makeItem(
                Material.NAME_TAG,
                mm("<aqua>Edit Name</aqua>"),
                List.of(
                        mm("<gray>Current: </gray><white>" + draft.getName() + "</white>"),
                        mm("<yellow>Click to change</yellow>")
                )
        ));

        inv.setItem(12, makeItem(
                Material.OAK_SIGN,
                mm("<aqua>Set Prefix</aqua>"),
                List.of(
                        mm("<gray>Current: </gray>").append(
                                draft.getPrefix().isEmpty() ? mm("<dark_gray>None</dark_gray>") : RankManager.parseFormat(draft.getPrefix())),
                        mm("<gray>Supports & color codes</gray>"),
                        mm("<yellow>Click to change</yellow>")
                )
        ));

        inv.setItem(14, makeItem(
                Material.BIRCH_SIGN,
                mm("<aqua>Set Suffix</aqua>"),
                List.of(
                        mm("<gray>Current: </gray>").append(
                                draft.getSuffix().isEmpty() ? mm("<dark_gray>None</dark_gray>") : RankManager.parseFormat(draft.getSuffix())),
                        mm("<gray>Supports & color codes</gray>"),
                        mm("<yellow>Click to change</yellow>")
                )
        ));

        inv.setItem(16, makeItem(
                Material.CYAN_DYE,
                mm("<aqua>Set Color</aqua>"),
                List.of(
                        mm("<gray>Current: </gray>").append(RankManager.parseFormat(draft.getColor() + "Sample")),
                        mm("<gray>Supports & color codes</gray>"),
                        mm("<yellow>Click to change</yellow>")
                )
        ));

        inv.setItem(28, makeItem(
                Material.ANVIL,
                mm("<aqua>Set Weight / Priority</aqua>"),
                List.of(
                        mm("<gray>Current: </gray><white>" + draft.getWeight() + "</white>"),
                        mm("<gray>Higher weight = higher in TAB</gray>"),
                        mm("<yellow>Click to change</yellow>")
                )
        ));

        inv.setItem(30, makeItem(
                draft.isDefault() ? Material.NETHER_STAR : Material.GRAY_DYE,
                mm("<aqua>Default Rank</aqua>"),
                List.of(
                        mm("<gray>Status: </gray>" + (draft.isDefault() ? "<green>Enabled</green>" : "<red>Disabled</red>")),
                        mm("<yellow>Click to toggle</yellow>")
                )
        ));

        inv.setItem(32, makeItem(
                Material.ENDER_EYE,
                mm("<aqua>Visibility Settings</aqua>"),
                List.of(
                        mm("<gray>Nametag: </gray>" + (draft.isShowNametag() ? "<green>Shown</green>" : "<red>Hidden</red>")),
                        mm("<gray>TAB: </gray>" + (draft.isShowTab() ? "<green>Shown</green>" : "<red>Hidden</red>")),
                        mm("<gray>Chat: </gray>" + (draft.isShowChat() ? "<green>Shown</green>" : "<red>Hidden</red>")),
                        mm("<yellow>Click to configure</yellow>")
                )
        ));

        inv.setItem(34, makeItem(
                Material.WRITABLE_BOOK,
                mm("<aqua>Permissions</aqua>"),
                List.of(
                        mm("<gray>Assigned: </gray><white>" + draft.getPermissions().size() + "</white>"),
                        mm("<yellow>Click to browse permissions</yellow>")
                )
        ));

        inv.setItem(45, makeItem(
                isCreating ? Material.RED_CONCRETE : Material.ARROW,
                mm(isCreating ? "<red>Cancel</red>" : "<gray>Back</gray>"),
                List.of(mm(isCreating ? "<gray>Discard this new rank</gray>" : "<gray>Return to rank list</gray>"))
        ));

        inv.setItem(49, makeItem(
                Material.BOOK,
                mm("<aqua>Rank Info</aqua>"),
                List.of(
                        mm("<gray>ID: </gray><white>" + draft.getId() + "</white>"),
                        mm("<gray>Name: </gray><white>" + draft.getName() + "</white>"),
                        mm("<gray>Prefix: </gray>").append(draft.getPrefix().isEmpty() ? mm("<dark_gray>None</dark_gray>") : RankManager.parseFormat(draft.getPrefix())),
                        mm("<gray>Suffix: </gray>").append(draft.getSuffix().isEmpty() ? mm("<dark_gray>None</dark_gray>") : RankManager.parseFormat(draft.getSuffix())),
                        mm("<gray>Color: </gray>").append(RankManager.parseFormat(draft.getColor() + "Sample")),
                        mm("<gray>Weight: </gray><white>" + draft.getWeight() + "</white>"),
                        mm("<gray>Default: </gray>" + (draft.isDefault() ? "<green>Yes</green>" : "<red>No</red>")),
                        mm("<gray>Visibility: </gray><white>"
                                + (draft.isShowNametag() ? "Tag " : "")
                                + (draft.isShowTab() ? "Tab " : "")
                                + (draft.isShowChat() ? "Chat" : "") + "</white>"),
                        mm("<gray>Permissions: </gray><white>" + draft.getPermissions().size() + "</white>")
                )
        ));

        inv.setItem(53, makeItem(
                Material.LIME_CONCRETE,
                mm("<green>Save Rank</green>"),
                List.of(mm("<gray>Save changes and apply to online players</gray>"))
        ));

        player.openInventory(inv);
    }

    public static void openVisibilityMenu(Player player, RankManager.Rank draft) {
        Inventory inv = Bukkit.createInventory(
                new RankHolder(MenuType.VISIBILITY),
                27,
                mm("<aqua>Visibility</aqua> <dark_gray>|</dark_gray> <white>" + draft.getName() + "</white>")
        );

        ItemStack filler = makeItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "), List.of());
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, filler);
        }

        inv.setItem(12, makeItem(
                draft.isShowNametag() ? Material.LIME_DYE : Material.GRAY_DYE,
                mm("<aqua>Nametag Visibility</aqua>"),
                List.of(
                        mm("<gray>Status: </gray>" + (draft.isShowNametag() ? "<green>Shown</green>" : "<red>Hidden</red>")),
                        mm("<yellow>Click to toggle</yellow>")
                )
        ));

        inv.setItem(16, makeItem(
                draft.isShowTab() ? Material.LIME_DYE : Material.GRAY_DYE,
                mm("<aqua>TAB Visibility</aqua>"),
                List.of(
                        mm("<gray>Status: </gray>" + (draft.isShowTab() ? "<green>Shown</green>" : "<red>Hidden</red>")),
                        mm("<yellow>Click to toggle</yellow>")
                )
        ));

        inv.setItem(30, makeItem(
                draft.isShowChat() ? Material.LIME_DYE : Material.GRAY_DYE,
                mm("<aqua>Chat Visibility</aqua>"),
                List.of(
                        mm("<gray>Status: </gray>" + (draft.isShowChat() ? "<green>Shown</green>" : "<red>Hidden</red>")),
                        mm("<gray>Only affects prefix/suffix, not rank color</gray>"),
                        mm("<yellow>Click to toggle</yellow>")
                )
        ));

        inv.setItem(22, makeItem(
                Material.ARROW,
                mm("<gray>Back</gray>"),
                List.of(mm("<gray>Return to rank editor</gray>"))
        ));

        player.openInventory(inv);
    }

    public static void openPermissionBrowser(Player player, RankManager.Rank draft, Set<String> pendingPerms, int page) {
        List<Permission> allPerms = new ArrayList<>(Bukkit.getPluginManager().getPermissions());
        allPerms.sort(Comparator.comparing(Permission::getName, String.CASE_INSENSITIVE_ORDER));

        int perPage = 45;
        int totalPages = Math.max(1, (int) Math.ceil(allPerms.size() / (double) perPage));
        int safePage = Math.max(0, Math.min(page, totalPages - 1));

        Inventory inv = Bukkit.createInventory(
                new RankHolder(MenuType.PERMISSIONS),
                54,
                mm("<aqua>Permissions</aqua> <dark_gray>|</dark_gray> <gray>Page " + (safePage + 1) + "/" + totalPages + "</gray>")
        );

        int start = safePage * perPage;
        int end = Math.min(allPerms.size(), start + perPage);
        for (int i = start; i < end; i++) {
            Permission perm = allPerms.get(i);
            boolean has = pendingPerms.contains(perm.getName());
            inv.setItem(i - start, makeItem(
                    has ? Material.LIME_DYE : Material.GRAY_DYE,
                    mm((has ? "<green>" : "<red>") + perm.getName() + (has ? "</green>" : "</red>")),
                    List.of(
                            mm("<gray>Status: </gray>" + (has ? "<green>Enabled</green>" : "<red>Disabled</red>")),
                            mm("<yellow>Click to toggle</yellow>")
                    )
            ));
        }

        ItemStack filler = makeItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "), List.of());
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, filler);
        }

        if (safePage > 0) {
            inv.setItem(45, makeItem(Material.ARROW, mm("<aqua>Previous Page</aqua>"), List.of()));
        }

        inv.setItem(48, makeItem(
                Material.ARROW,
                mm("<gray>Back</gray>"),
                List.of(mm("<gray>Discard unsaved permission changes</gray>"))
        ));

        inv.setItem(50, makeItem(
                Material.LIME_CONCRETE,
                mm("<green>Save Permissions</green>"),
                List.of(mm("<gray>Apply selected permissions to draft</gray>"))
        ));

        if (safePage + 1 < totalPages) {
            inv.setItem(53, makeItem(Material.ARROW, mm("<aqua>Next Page</aqua>"), List.of()));
        }

        player.openInventory(inv);
    }

    private static Component mm(String raw) {
        return MM.deserialize("<!italic>" + raw).decoration(TextDecoration.ITALIC, false);
    }

    private static ItemStack makeItem(Material material, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(name.decoration(TextDecoration.ITALIC, false));
            List<Component> cleanLore = new ArrayList<>(lore.size());
            for (Component c : lore) {
                cleanLore.add(c.decoration(TextDecoration.ITALIC, false));
            }
            meta.lore(cleanLore);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}

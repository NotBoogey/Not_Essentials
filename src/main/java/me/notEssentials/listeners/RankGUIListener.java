package me.notEssentials.listeners;

import me.notEssentials.gui.RankGUI;
import me.notEssentials.managers.RankManager;
import me.notEssentials.utils.ChatInputUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.permissions.Permission;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class RankGUIListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final RankManager rankManager;
    private final ChatInputUtil chatInputUtil;
    private static final Map<UUID, EditorSession> sessions = new HashMap<>();
    private final Map<UUID, java.util.function.Consumer<String>> chatInputs = new HashMap<>();

    public static void startSession(Player player, RankManager.Rank draft, boolean isCreating) {
        sessions.put(player.getUniqueId(), new EditorSession(draft, isCreating));
    }

    public RankGUIListener(RankManager rankManager, ChatInputUtil chatInputUtil) {
        this.rankManager = rankManager;
        this.chatInputUtil = chatInputUtil;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!(event.getInventory().getHolder() instanceof RankGUI.RankHolder holder)) return;

        event.setCancelled(true);
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(event.getInventory())) {
            return;
        }

        int slot = event.getSlot();
        switch (holder.getType()) {
            case RANK_LIST -> handleRankList(player, slot);
            case RANK_EDITOR -> handleRankEditor(player, slot);
            case VISIBILITY -> handleVisibility(player, slot);
            case PERMISSIONS -> handlePermissions(player, slot);
        }
    }

    private void handleRankList(Player player, int slot) {
        if (slot == 49) {
            player.closeInventory();
            return;
        }

        if (slot >= 0 && slot < 45) {
            List<RankManager.Rank> ranks = rankManager.getAllRanksSorted();
            if (slot < ranks.size()) {
                RankManager.Rank draft = ranks.get(slot).copy();
                sessions.put(player.getUniqueId(), new EditorSession(draft, false));
                RankGUI.openRankEditor(player, draft, false);
            }
        }
    }

    private void handleRankEditor(Player player, int slot) {
        EditorSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            RankGUI.openRankList(player, rankManager);
            return;
        }
        RankManager.Rank draft = session.draft;

        switch (slot) {
            case 10 -> {
                player.closeInventory();
                openSign(player, "Enter rank name", "above", input -> {
                    if (!input.isEmpty()) draft.setName(input);
                    RankGUI.openRankEditor(player, draft, session.isCreating);
                });
            }
            case 12 -> {
                player.closeInventory();
                openSign(player, "Enter prefix (&)", "or blank for none", input -> {
                    draft.setPrefix(input);
                    RankGUI.openRankEditor(player, draft, session.isCreating);
                });
            }
            case 14 -> {
                player.closeInventory();
                openSign(player, "Enter suffix (&)", "or blank for none", input -> {
                    draft.setSuffix(input);
                    RankGUI.openRankEditor(player, draft, session.isCreating);
                });
            }
            case 16 -> {
                player.closeInventory();
                openSign(player, "Enter color (&)", "e.g. &c or &b", input -> {
                    if (!input.isEmpty()) draft.setColor(input);
                    RankGUI.openRankEditor(player, draft, session.isCreating);
                });
            }
            case 28 -> {
                player.closeInventory();
                openSign(player, "Enter weight", "(integer)", input -> {
                    try {
                        draft.setWeight(Integer.parseInt(input.trim()));
                    } catch (NumberFormatException ignored) {
                        player.sendMessage(MM.deserialize("<!italic><red>Invalid integer weight.</red>"));
                    }
                    RankGUI.openRankEditor(player, draft, session.isCreating);
                });
            }
            case 30 -> {
                draft.setDefault(!draft.isDefault());
                RankGUI.openRankEditor(player, draft, session.isCreating);
            }
            case 32 -> RankGUI.openVisibilityMenu(player, draft);
            case 34 -> {
                session.pendingPerms = new HashSet<>(draft.getPermissions());
                session.permPage = 0;
                RankGUI.openPermissionBrowser(player, draft, session.pendingPerms, session.permPage);
            }
            case 45 -> {
                sessions.remove(player.getUniqueId());
                if (session.isCreating) {
                    player.closeInventory();
                } else {
                    RankGUI.openRankList(player, rankManager);
                }
            }
            case 53 -> {
                rankManager.saveRank(draft);
                sessions.remove(player.getUniqueId());
                player.sendMessage(MM.deserialize("<!italic><green>Saved rank </green><white>" + draft.getName() + "</white><green>.</green>"));
                RankGUI.openRankList(player, rankManager);
            }
        }
    }

    private void handleVisibility(Player player, int slot) {
        EditorSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            RankGUI.openRankList(player, rankManager);
            return;
        }
        RankManager.Rank draft = session.draft;

        switch (slot) {
            case 12 -> {
                draft.setShowNametag(!draft.isShowNametag());
                RankGUI.openVisibilityMenu(player, draft);
            }
            case 16 -> {
                draft.setShowTab(!draft.isShowTab());
                RankGUI.openVisibilityMenu(player, draft);
            }
            case 30 -> {
                draft.setShowChat(!draft.isShowChat());
                RankGUI.openVisibilityMenu(player, draft);
            }
            case 22 -> RankGUI.openRankEditor(player, draft, session.isCreating);
        }
    }

    private void handlePermissions(Player player, int slot) {
        EditorSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            RankGUI.openRankList(player, rankManager);
            return;
        }

        List<Permission> allPerms = new ArrayList<>(Bukkit.getPluginManager().getPermissions());
        allPerms.sort(Comparator.comparing(Permission::getName, String.CASE_INSENSITIVE_ORDER));
        int perPage = 45;
        int totalPages = Math.max(1, (int) Math.ceil(allPerms.size() / (double) perPage));

        if (slot >= 0 && slot < perPage) {
            int index = session.permPage * perPage + slot;
            if (index < allPerms.size()) {
                String permName = allPerms.get(index).getName();
                if (!session.pendingPerms.remove(permName)) {
                    session.pendingPerms.add(permName);
                }
                RankGUI.openPermissionBrowser(player, session.draft, session.pendingPerms, session.permPage);
            }
            return;
        }

        switch (slot) {
            case 45 -> {
                if (session.permPage > 0) {
                    session.permPage--;
                    RankGUI.openPermissionBrowser(player, session.draft, session.pendingPerms, session.permPage);
                }
            }
            case 48 -> {
                session.pendingPerms = null;
                RankGUI.openRankEditor(player, session.draft, session.isCreating);
            }
            case 50 -> {
                if (session.pendingPerms != null) {
                    session.draft.getPermissions().clear();
                    session.draft.getPermissions().addAll(session.pendingPerms);
                    session.pendingPerms = null;
                }
                RankGUI.openRankEditor(player, session.draft, session.isCreating);
            }
            case 53 -> {
                if (session.permPage + 1 < totalPages) {
                    session.permPage++;
                    RankGUI.openPermissionBrowser(player, session.draft, session.pendingPerms, session.permPage);
                }
            }
        }
    }

    private void openSign(Player player, String l1, String l2, java.util.function.Consumer<String> cb) {
        chatInputs.put(player.getUniqueId(), cb);
        player.sendMessage(MM.deserialize(
                "<gradient:#00D4FF:#007BFF>Ranks</gradient> <dark_gray>>></dark_gray> <aqua>" + l1 + " " + l2
                        + "</aqua> <gray>(Type in chat, or type </gray><red>cancel</red><gray>)</gray>"
        ));
    }

    @EventHandler
    public void onChatInput(AsyncChatEvent event) {
        Player player = event.getPlayer();
        java.util.function.Consumer<String> cb = chatInputs.remove(player.getUniqueId());
        if (cb == null) return;

        event.setCancelled(true);
        String msg = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        org.bukkit.Bukkit.getScheduler().runTask(
                org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(RankGUIListener.class),
                () -> {
                    if (msg.equalsIgnoreCase("cancel")) {
                        EditorSession s = sessions.get(player.getUniqueId());
                        if (s != null) {
                            RankGUI.openRankEditor(player, s.draft, s.isCreating);
                        }
                    } else {
                        cb.accept(msg);
                    }
                }
        );
    }

    private static final class EditorSession {
        final RankManager.Rank draft;
        final boolean isCreating;
        Set<String> pendingPerms;
        int permPage;

        EditorSession(RankManager.Rank draft, boolean isCreating) {
            this.draft = draft;
            this.isCreating = isCreating;
        }
    }
}

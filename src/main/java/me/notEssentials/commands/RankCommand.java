package me.notEssentials.commands;

import me.notEssentials.gui.RankGUI;
import me.notEssentials.managers.RankManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public final class RankCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final String PERM_ADMIN = "not.rank.admin";
    private final RankManager rankManager;

    public RankCommand(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(PERM_ADMIN)) {
            sender.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
            return true;
        }

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(MM.deserialize("<red>Only players can open the Rank GUI.</red>"));
                return true;
            }
            RankGUI.openRankList(player, rankManager);
            return true;
        }

        if (args[0].equalsIgnoreCase("create") && args.length >= 2) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(MM.deserialize("<red>Only players can use the Rank Creation GUI.</red>"));
                return true;
            }
            String name = args[1];
            String id = name.toLowerCase().replaceAll("[^a-z0-9_]", "");
            if (id.isEmpty()) {
                player.sendMessage(MM.deserialize("<red>Invalid rank name.</red>"));
                return true;
            }
            if (rankManager.getRank(id) != null) {
                player.sendMessage(MM.deserialize("<red>A rank with that ID already exists.</red>"));
                return true;
            }
            RankManager.Rank draft = new RankManager.Rank(
                    id, name, "&7[" + name + "]", "", "&7", 0, false, true, true, true, new HashSet<>()
            );
            me.notEssentials.listeners.RankGUIListener.startSession(player, draft, true);
            RankGUI.openRankEditor(player, draft, true);
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length >= 3) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            RankManager.Rank rank = rankManager.getRank(args[2]);
            if (rank == null) {
                sender.sendMessage(MM.deserialize("<red>Rank not found: </red><white>" + args[2] + "</white>"));
                return true;
            }
            rankManager.setPlayerRank(target.getUniqueId(), rank.getId());
            sender.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Ranks</gradient> <dark_gray>>></dark_gray> <gray>Set </gray><white>"
                            + (target.getName() != null ? target.getName() : args[1])
                            + "</white><gray>'s rank to </gray>"
            ).append(RankManager.parseFormat(rank.getColor() + rank.getName())));
            return true;
        }

        if (args[0].equalsIgnoreCase("delete") && args.length >= 2) {
            RankManager.Rank rank = rankManager.getRank(args[1]);
            if (rank == null) {
                sender.sendMessage(MM.deserialize("<red>Rank not found: </red><white>" + args[1] + "</white>"));
                return true;
            }
            rankManager.deleteRank(rank.getId());
            sender.sendMessage(MM.deserialize("<gradient:#00D4FF:#007BFF>Ranks</gradient> <dark_gray>>></dark_gray> <red>Deleted rank </red><white>" + rank.getName() + "</white>"));
            return true;
        }

        sender.sendMessage(MM.deserialize("<gray>Usage: </gray><aqua>/rank [create <name> | set <player> <rank> | delete <rank>]</aqua>"));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission(PERM_ADMIN)) return List.of();
        if (args.length == 1) return List.of("create", "set", "delete");
        if (args.length == 2 && args[0].equalsIgnoreCase("set")) return null;
        if ((args.length == 3 && args[0].equalsIgnoreCase("set"))
                || (args.length == 2 && args[0].equalsIgnoreCase("delete"))) {
            List<String> ids = new ArrayList<>();
            for (RankManager.Rank r : rankManager.getAllRanksSorted()) ids.add(r.getId());
            return ids;
        }
        return List.of();
    }
}

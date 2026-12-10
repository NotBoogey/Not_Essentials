package me.notEssentials.commands;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class GamemodeCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final String PERM_SELF = "not.gamemode";
    public static final String PERM_OTHERS = "not.gamemode.others";

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String cmdName = command.getName().toLowerCase();
        GameMode mode = switch (cmdName) {
            case "gmc" -> GameMode.CREATIVE;
            case "gms" -> GameMode.SURVIVAL;
            case "gma" -> GameMode.ADVENTURE;
            case "gmsp" -> GameMode.SPECTATOR;
            default -> null;
        };

        String targetArg = null;
        if (mode == null) {
            if (args.length < 1) {
                sender.sendMessage(MM.deserialize("<gray>Usage: </gray><aqua>/gamemode <creative|survival|adventure|spectator> [player]</aqua>"));
                return true;
            }
            mode = parseGameMode(args[0]);
            if (mode == null) {
                sender.sendMessage(MM.deserialize("<red>Invalid gamemode: </red><white>" + args[0] + "</white>"));
                return true;
            }
            if (args.length >= 2) {
                targetArg = args[1];
            }
        } else if (args.length >= 1) {
            targetArg = args[0];
        }

        Player target;
        if (targetArg != null) {
            if (!sender.hasPermission(PERM_OTHERS)) {
                sender.sendMessage(MM.deserialize("<red>You do not have permission to change other players' gamemode.</red>"));
                return true;
            }
            target = Bukkit.getPlayerExact(targetArg);
            if (target == null) {
                sender.sendMessage(MM.deserialize("<red>Player not found: </red><white>" + targetArg + "</white>"));
                return true;
            }
        } else {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(MM.deserialize("<red>Specify a player from console.</red>"));
                return true;
            }
            if (!p.hasPermission(PERM_SELF)) {
                p.sendMessage(MM.deserialize("<red>You do not have permission to use this command.</red>"));
                return true;
            }
            target = p;
        }

        target.setGameMode(mode);
        String modeName = mode.name().charAt(0) + mode.name().substring(1).toLowerCase();
        target.sendMessage(MM.deserialize("<gradient:#00D4FF:#007BFF>Gamemode</gradient> <dark_gray>>></dark_gray> <gray>Set to </gray><aqua>" + modeName + "</aqua>"));
        if (!target.equals(sender)) {
            sender.sendMessage(MM.deserialize("<gradient:#00D4FF:#007BFF>Gamemode</gradient> <dark_gray>>></dark_gray> <gray>Set </gray><white>" + target.getName() + "</white><gray>'s gamemode to </gray><aqua>" + modeName + "</aqua>"));
        }
        return true;
    }

    private static GameMode parseGameMode(String input) {
        return switch (input.toLowerCase()) {
            case "creative", "c", "1" -> GameMode.CREATIVE;
            case "survival", "s", "0" -> GameMode.SURVIVAL;
            case "adventure", "a", "2" -> GameMode.ADVENTURE;
            case "spectator", "sp", "3" -> GameMode.SPECTATOR;
            default -> null;
        };
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (command.getName().equalsIgnoreCase("gamemode")) {
            if (args.length == 1) {
                return List.of("creative", "survival", "adventure", "spectator");
            }
            if (args.length == 2 && sender.hasPermission(PERM_OTHERS)) {
                return null;
            }
        } else if (args.length == 1 && sender.hasPermission(PERM_OTHERS)) {
            return null;
        }
        return List.of();
    }
}

package me.notEssentials.managers;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.lang.reflect.Method;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TabManager {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final NotEssentials plugin;
    private FileConfiguration tabConfig;
    private BukkitTask task;
    private Method papiSetPlaceholders;

    public TabManager(NotEssentials plugin) {
        this.plugin = plugin;
        initPlaceholderApi();
        reload();
    }

    private void initPlaceholderApi() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try {
                Class<?> papiClass = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                papiSetPlaceholders = papiClass.getMethod("setPlaceholders", Player.class, String.class);
            } catch (ReflectiveOperationException ignored) {
                papiSetPlaceholders = null;
            }
        }
    }

    public void reload() {
        stop();

        File file = new File(plugin.getDataFolder(), "tabs.yml");
        if (!file.exists()) {
            plugin.saveResource("tabs.yml", false);
        }
        tabConfig = YamlConfiguration.loadConfiguration(file);

        if (!tabConfig.getBoolean("enabled", true)) {
            return;
        }

        long interval = Math.max(1L, tabConfig.getLong("update-interval-ticks", 20L));
        updateAll();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAll, interval, interval);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void updateAll() {
        if (tabConfig == null || !tabConfig.getBoolean("enabled", true)) return;
        for (Player player : Bukkit.getOnlinePlayers()) {
            updatePlayer(player);
        }
    }

    public void updatePlayer(Player player) {
        if (tabConfig == null || !tabConfig.getBoolean("enabled", true)) return;

        List<String> headerLines = tabConfig.getStringList("header");
        List<String> footerLines = tabConfig.getStringList("footer");

        Component header = formatLines(player, headerLines);
        Component footer = formatLines(player, footerLines);

        player.sendPlayerListHeaderAndFooter(header, footer);

        RankManager rankManager = plugin.getRankManager();
        if (rankManager != null) {
            RankManager.Rank rank = rankManager.getPlayerRank(player.getUniqueId());
            if (rank != null) {
                rankManager.applyVisuals(player, rank);
            }
        }
    }

    private Component formatLines(Player player, List<String> lines) {
        if (lines.isEmpty()) return Component.empty();
        String joined = String.join("\n", lines);
        return format(player, joined);
    }

    private Component format(Player player, String text) {
        String resolved = applyPlaceholders(player, text);
        String miniMessageText = legacyToMiniMessage(resolved);
        return MM.deserialize(miniMessageText);
    }

    private String applyPlaceholders(Player player, String text) {
        double tps = Bukkit.getTPS().length > 0 ? Math.min(20.0, Bukkit.getTPS()[0]) : 20.0;
        String result = text
                .replace("%player%", player.getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%ping%", String.valueOf(player.getPing()))
                .replace("%tps%", String.format("%.1f", tps))
                .replace("%world%", player.getWorld().getName())
                .replace("%health%", String.format("%.1f", player.getHealth()))
                .replace("%food%", String.valueOf(player.getFoodLevel()))
                .replace("%xp_level%", String.valueOf(player.getLevel()))
                .replace("%time%", LocalTime.now().format(TIME_FORMAT));

        if (papiSetPlaceholders != null) {
            try {
                result = (String) papiSetPlaceholders.invoke(null, player, result);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return result;
    }

    private static String legacyToMiniMessage(String input) {
        Matcher matcher = HEX_PATTERN.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "<#" + matcher.group(1) + ">");
        }
        matcher.appendTail(sb);

        return sb.toString()
                .replace("&0", "<black>")
                .replace("&1", "<dark_blue>")
                .replace("&2", "<dark_green>")
                .replace("&3", "<dark_aqua>")
                .replace("&4", "<dark_red>")
                .replace("&5", "<dark_purple>")
                .replace("&6", "<gold>")
                .replace("&7", "<gray>")
                .replace("&8", "<dark_gray>")
                .replace("&9", "<blue>")
                .replace("&a", "<green>")
                .replace("&b", "<aqua>")
                .replace("&c", "<red>")
                .replace("&d", "<light_purple>")
                .replace("&e", "<yellow>")
                .replace("&f", "<white>")
                .replace("&k", "<obfuscated>")
                .replace("&l", "<bold>")
                .replace("&m", "<strikethrough>")
                .replace("&n", "<underlined>")
                .replace("&o", "<italic>")
                .replace("&r", "<reset>");
    }
}

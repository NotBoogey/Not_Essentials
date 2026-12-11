package me.notEssentials.managers;

import me.notEssentials.NotEssentials;
import me.notEssentials.commands.VanishCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class RankManager {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer AMP = LegacyComponentSerializer.legacyAmpersand();

    private final NotEssentials plugin;
    private final File file;
    private FileConfiguration config;

    private final Map<String, Rank> ranks = new LinkedHashMap<>();
    private final Map<UUID, String> playerRanks = new HashMap<>();
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();
    private Scoreboard rankScoreboard;

    public RankManager(NotEssentials plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "ranks.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException ignored) {
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
        ranks.clear();
        playerRanks.clear();

        ConfigurationSection ranksSec = config.getConfigurationSection("ranks");
        if (ranksSec != null) {
            for (String id : ranksSec.getKeys(false)) {
                ConfigurationSection s = ranksSec.getConfigurationSection(id);
                if (s == null) continue;
                Rank r = new Rank(
                        id,
                        s.getString("name", id),
                        s.getString("prefix", ""),
                        s.getString("suffix", ""),
                        s.getString("color", "&7"),
                        s.getInt("weight", 0),
                        s.getBoolean("default", false),
                        s.getBoolean("visibility.nametag", true),
                        s.getBoolean("visibility.tab", true),
                        s.getBoolean("visibility.chat", true),
                        new HashSet<>(s.getStringList("permissions"))
                );
                ranks.put(id.toLowerCase(), r);
            }
        }

        if (ranks.isEmpty()) {
            Rank def = new Rank("default", "Member", "&7[Member]", "", "&7", 0, true, true, true, true, new HashSet<>());
            ranks.put("default", def);
            saveRank(def);
        }

        ConfigurationSection playersSec = config.getConfigurationSection("players");
        if (playersSec != null) {
            for (String uuidStr : playersSec.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    String rankId = playersSec.getString(uuidStr, "default").toLowerCase();
                    if (ranks.containsKey(rankId)) {
                        playerRanks.put(uuid, rankId);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        // Clean up any leftover ne_ teams from main scoreboard and use a dedicated scoreboard
        Scoreboard mainSb = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team t : new ArrayList<>(mainSb.getTeams())) {
            if (t.getName().startsWith("ne_")) {
                t.unregister();
            }
        }
        this.rankScoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        refreshAllOnline();
    }

    public void saveRank(Rank rank) {
        String key = rank.getId().toLowerCase();
        ranks.put(key, rank);
        if (rank.isDefault()) {
            for (Rank other : ranks.values()) {
                if (!other.getId().equalsIgnoreCase(key) && other.isDefault()) {
                    other.setDefault(false);
                    config.set("ranks." + other.getId().toLowerCase() + ".default", false);
                }
            }
        }
        String base = "ranks." + key + ".";
        config.set(base + "name", rank.getName());
        config.set(base + "prefix", rank.getPrefix());
        config.set(base + "suffix", rank.getSuffix());
        config.set(base + "color", rank.getColor());
        config.set(base + "weight", rank.getWeight());
        config.set(base + "default", rank.isDefault());
        config.set(base + "visibility.nametag", rank.isShowNametag());
        config.set(base + "visibility.tab", rank.isShowTab());
        config.set(base + "visibility.chat", rank.isShowChat());
        config.set(base + "permissions", new ArrayList<>(rank.getPermissions()));
        saveFile();
        // Clean up any leftover ne_ teams from main scoreboard and use a dedicated scoreboard
        Scoreboard mainSb = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team t : new ArrayList<>(mainSb.getTeams())) {
            if (t.getName().startsWith("ne_")) {
                t.unregister();
            }
        }
        this.rankScoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        refreshAllOnline();
    }

    public void deleteRank(String id) {
        String key = id.toLowerCase();
        ranks.remove(key);
        config.set("ranks." + key, null);
        saveFile();
        // Clean up any leftover ne_ teams from main scoreboard and use a dedicated scoreboard
        Scoreboard mainSb = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team t : new ArrayList<>(mainSb.getTeams())) {
            if (t.getName().startsWith("ne_")) {
                t.unregister();
            }
        }
        this.rankScoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        refreshAllOnline();
    }

    public void setPlayerRank(UUID uuid, String rankId) {
        String key = rankId.toLowerCase();
        playerRanks.put(uuid, key);
        config.set("players." + uuid, key);
        saveFile();
        Player p = Bukkit.getPlayer(uuid);
        if (p != null && p.isOnline()) {
            applyToPlayer(p);
        }
    }

    public Rank getRank(String id) {
        return ranks.get(id.toLowerCase());
    }

    public Rank getDefaultRank() {
        for (Rank r : ranks.values()) {
            if (r.isDefault()) return r;
        }
        return ranks.values().stream().findFirst().orElse(null);
    }

    public Rank getPlayerRank(UUID uuid) {
        String id = playerRanks.get(uuid);
        if (id != null && ranks.containsKey(id)) {
            return ranks.get(id);
        }
        return getDefaultRank();
    }

    public List<Rank> getAllRanksSorted() {
        List<Rank> list = new ArrayList<>(ranks.values());
        list.sort(Comparator.comparingInt(Rank::getWeight).reversed().thenComparing(Rank::getName));
        return list;
    }

    public void refreshAllOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            applyToPlayer(p);
        }
    }

    public void applyToPlayer(Player player) {
        PermissionAttachment old = attachments.remove(player.getUniqueId());
        if (old != null) {
            player.removeAttachment(old);
        }
        Rank rank = getPlayerRank(player.getUniqueId());
        if (rank == null) return;

        PermissionAttachment att = player.addAttachment(plugin);
        HashSet<String> granted = new HashSet<>();
        for (String perm : rank.getPermissions()) {
            grantPermissionRecursively(att, perm, granted);
        }
        attachments.put(player.getUniqueId(), att);
        player.recalculatePermissions();

        applyVisuals(player, rank);
    }

    private void grantPermissionRecursively(PermissionAttachment att, String perm, HashSet<String> visited) {
        if (perm == null || !visited.add(perm)) return;
        att.setPermission(perm, true);
        Permission bukkitPerm = Bukkit.getPluginManager().getPermission(perm);
        if (bukkitPerm != null) {
            for (Map.Entry<String, Boolean> child : bukkitPerm.getChildren().entrySet()) {
                if (Boolean.TRUE.equals(child.getValue())) {
                    grantPermissionRecursively(att, child.getKey(), visited);
                }
            }
        }
    }

    public void applyVisuals(Player player, Rank rank) {
        boolean hidden = VanishCommand.VANISHED.contains(player.getUniqueId())
                || player.hasPotionEffect(PotionEffectType.INVISIBILITY);

        Component colorComp = parseFormat(rank.getColor());
        Component prefixComp = parseFormat(rank.getPrefix());
        Component suffixComp = parseFormat(rank.getSuffix());

        // TAB List name
        Component tabName = Component.empty();
        if (rank.isShowTab() && !rank.getPrefix().isEmpty()) {
            tabName = tabName.append(prefixComp).append(Component.text(" "));
        }
        tabName = tabName.append(colorComp.append(Component.text(player.getName())));
        if (rank.isShowTab() && !rank.getSuffix().isEmpty()) {
            tabName = tabName.append(Component.text(" ")).append(suffixComp);
        }
        player.playerListName(tabName.decoration(TextDecoration.ITALIC, false));

        // Dedicated Scoreboard for TAB sorting + Nametag (keeps /team list clean)
        if (rankScoreboard == null) {
            rankScoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        }
        if (!player.getScoreboard().equals(rankScoreboard)) {
            player.setScoreboard(rankScoreboard);
        }
        for (Team t : rankScoreboard.getTeams()) {
            if (t.getName().startsWith("ne_") && t.hasEntry(player.getName())) {
                t.removeEntry(player.getName());
            }
        }
        int invWeight = Math.max(0, 9999 - rank.getWeight());
        String teamName = String.format("ne_%04d_%s", invWeight, rank.getId().toLowerCase());
        if (teamName.length() > 16) teamName = teamName.substring(0, 16);

        Team team = rankScoreboard.getTeam(teamName);
        if (team == null) {
            team = rankScoreboard.registerNewTeam(teamName);
        }
        team.setOption(Team.Option.NAME_TAG_VISIBILITY,
                hidden ? Team.OptionStatus.NEVER : Team.OptionStatus.ALWAYS);
        net.kyori.adventure.text.format.TextColor tc = colorComp.color();
        if (tc == null && !colorComp.children().isEmpty()) {
            tc = colorComp.children().get(0).color();
        }
        if (tc != null) {
            team.color(net.kyori.adventure.text.format.NamedTextColor.nearestTo(tc));
        } else {
            team.color(net.kyori.adventure.text.format.NamedTextColor.WHITE);
        }
        team.prefix(rank.isShowNametag() && !rank.getPrefix().isEmpty()
                ? prefixComp.append(Component.text(" "))
                : Component.empty());
        team.suffix(rank.isShowNametag() && !rank.getSuffix().isEmpty()
                ? Component.text(" ").append(suffixComp)
                : Component.empty());
        if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }
    }

    public static Component parseFormat(String raw) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        if (raw.indexOf('<') >= 0 && raw.indexOf('>') > raw.indexOf('<')) {
            return MM.deserialize("<!italic>" + raw).decoration(TextDecoration.ITALIC, false);
        }
        return AMP.deserialize(raw).decoration(TextDecoration.ITALIC, false);
    }

    private void saveFile() {
        try {
            config.save(file);
        } catch (IOException ignored) {
        }
    }

    public static final class Rank {
        private final String id;
        private String name;
        private String prefix;
        private String suffix;
        private String color;
        private int weight;
        private boolean isDefault;
        private boolean showNametag;
        private boolean showTab;
        private boolean showChat;
        private final Set<String> permissions;

        public Rank(String id, String name, String prefix, String suffix, String color,
                    int weight, boolean isDefault, boolean showNametag, boolean showTab,
                    boolean showChat, Set<String> permissions) {
            this.id = id;
            this.name = name;
            this.prefix = prefix;
            this.suffix = suffix;
            this.color = color;
            this.weight = weight;
            this.isDefault = isDefault;
            this.showNametag = showNametag;
            this.showTab = showTab;
            this.showChat = showChat;
            this.permissions = permissions;
        }

        public Rank copy() {
            return new Rank(id, name, prefix, suffix, color, weight, isDefault,
                    showNametag, showTab, showChat, new HashSet<>(permissions));
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPrefix() { return prefix; }
        public void setPrefix(String prefix) { this.prefix = prefix; }
        public String getSuffix() { return suffix; }
        public void setSuffix(String suffix) { this.suffix = suffix; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public int getWeight() { return weight; }
        public void setWeight(int weight) { this.weight = weight; }
        public boolean isDefault() { return isDefault; }
        public void setDefault(boolean aDefault) { isDefault = aDefault; }
        public boolean isShowNametag() { return showNametag; }
        public void setShowNametag(boolean showNametag) { this.showNametag = showNametag; }
        public boolean isShowTab() { return showTab; }
        public void setShowTab(boolean showTab) { this.showTab = showTab; }
        public boolean isShowChat() { return showChat; }
        public void setShowChat(boolean showChat) { this.showChat = showChat; }
        public Set<String> getPermissions() { return permissions; }
    }
}

package me.notEssentials.managers;

import me.notEssentials.NotEssentials;
import me.notEssentials.utils.WaystoneShrineBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class WaystoneManager {

    private final NotEssentials plugin;
    private final File file;
    private FileConfiguration config;
    private final Map<String, Waystone> waystones = new HashMap<>();
    private final Map<String, String> blockToWaystoneId = new HashMap<>();

    public WaystoneManager(NotEssentials plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "waystones.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException ignored) {
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
        waystones.clear();
        blockToWaystoneId.clear();

        ConfigurationSection section = config.getConfigurationSection("waystones");
        if (section != null) {
            for (String id : section.getKeys(false)) {
                String name = section.getString(id + ".name", "Waystone");
                String worldName = section.getString(id + ".world", "world");
                int x = section.getInt(id + ".x");
                int y = section.getInt(id + ".y");
                int z = section.getInt(id + ".z");
                List<String> unlockedRaw = section.getStringList(id + ".unlocked");
                Set<UUID> unlocked = new HashSet<>();
                for (String u : unlockedRaw) {
                    try {
                        unlocked.add(UUID.fromString(u));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                Waystone ws = new Waystone(id, name, worldName, x, y, z, unlocked);
                waystones.put(id, ws);
                registerBlocks(ws);
            }
        }
    }

    public Waystone createWaystone(String name, Location baseLoc) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String worldName = baseLoc.getWorld().getName();
        int x = baseLoc.getBlockX();
        int y = baseLoc.getBlockY();
        int z = baseLoc.getBlockZ();

        WaystoneShrineBuilder.buildAt(baseLoc);

        Waystone ws = new Waystone(id, name, worldName, x, y, z, new HashSet<>());
        waystones.put(id, ws);
        registerBlocks(ws);
        saveWaystone(ws);
        return ws;
    }

    public void deleteWaystone(String id) {
        Waystone ws = waystones.remove(id);
        if (ws == null) return;

        unregisterBlocks(ws);
        Location base = ws.getBaseLocation();
        if (base != null) {
            WaystoneShrineBuilder.removeStructure(base);
        }
        config.set("waystones." + id, null);
        save();
    }

    public void renameWaystone(String id, String newName) {
        Waystone ws = waystones.get(id);
        if (ws == null) return;
        ws.setName(newName);
        saveWaystone(ws);
    }

    public void relocateWaystone(String id, Location newBase) {
        Waystone ws = waystones.get(id);
        if (ws == null) return;

        unregisterBlocks(ws);
        Location oldBase = ws.getBaseLocation();
        if (oldBase != null) {
            WaystoneShrineBuilder.removeStructure(oldBase);
        }

        WaystoneShrineBuilder.buildAt(newBase);
        ws.setLocation(newBase.getWorld().getName(), newBase.getBlockX(), newBase.getBlockY(), newBase.getBlockZ());
        registerBlocks(ws);
        saveWaystone(ws);
    }

    public boolean isProtectedBlock(Block block) {
        return blockToWaystoneId.containsKey(blockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ()));
    }

    public Waystone getWaystoneAt(Block block) {
        String id = blockToWaystoneId.get(blockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ()));
        return id != null ? waystones.get(id) : null;
    }

    public boolean isUnlocked(Player player, Waystone ws) {
        return ws.getUnlockedBy().contains(player.getUniqueId());
    }

    public void unlockWaystone(Player player, Waystone ws) {
        if (ws.getUnlockedBy().add(player.getUniqueId())) {
            saveWaystone(ws);
        }
    }

    public List<Waystone> getUnlockedWaystones(Player player) {
        List<Waystone> list = new ArrayList<>();
        for (Waystone ws : waystones.values()) {
            if (ws.getUnlockedBy().contains(player.getUniqueId())) {
                list.add(ws);
            }
        }
        return list;
    }

    public Collection<Waystone> getAllWaystones() {
        return waystones.values();
    }

    public Waystone getById(String id) {
        return waystones.get(id);
    }

    public void refreshAllWaystoneSkins() {
        for (Waystone ws : waystones.values()) {
            Location base = ws.getBaseLocation();
            if (base == null || !base.getChunk().isLoaded()) continue;
            WaystoneShrineBuilder.buildAt(base);
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            WaystoneShrineBuilder.updateVisibilityForPlayer(plugin, player, this);
        }
    }

    private void registerBlocks(Waystone ws) {
        String w = ws.getWorldName();
        int cx = ws.getX();
        int cy = ws.getY();
        int cz = ws.getZ();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                blockToWaystoneId.put(blockKey(w, cx + dx, cy, cz + dz), ws.getId());
            }
        }
        blockToWaystoneId.put(blockKey(w, cx, cy + 1, cz), ws.getId());
        blockToWaystoneId.put(blockKey(w, cx, cy + 2, cz), ws.getId());
        blockToWaystoneId.put(blockKey(w, cx, cy + 3, cz), ws.getId());
    }

    private void unregisterBlocks(Waystone ws) {
        String w = ws.getWorldName();
        int cx = ws.getX();
        int cy = ws.getY();
        int cz = ws.getZ();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                blockToWaystoneId.remove(blockKey(w, cx + dx, cy, cz + dz));
            }
        }
        blockToWaystoneId.remove(blockKey(w, cx, cy + 1, cz));
        blockToWaystoneId.remove(blockKey(w, cx, cy + 2, cz));
        blockToWaystoneId.remove(blockKey(w, cx, cy + 3, cz));
    }

    private void saveWaystone(Waystone ws) {
        String path = "waystones." + ws.getId();
        config.set(path + ".name", ws.getName());
        config.set(path + ".world", ws.getWorldName());
        config.set(path + ".x", ws.getX());
        config.set(path + ".y", ws.getY());
        config.set(path + ".z", ws.getZ());
        config.set(path + ".unlocked", ws.getUnlockedBy().stream().map(UUID::toString).toList());
        save();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException ignored) {
        }
    }

    private static String blockKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public static final class Waystone {
        private final String id;
        private String name;
        private String worldName;
        private int x;
        private int y;
        private int z;
        private final Set<UUID> unlockedBy;

        public Waystone(String id, String name, String worldName, int x, int y, int z, Set<UUID> unlockedBy) {
            this.id = id;
            this.name = name;
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.unlockedBy = unlockedBy;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getWorldName() { return worldName; }
        public int getX() { return x; }
        public int getY() { return y; }
        public int getZ() { return z; }
        public Set<UUID> getUnlockedBy() { return unlockedBy; }

        public void setLocation(String worldName, int x, int y, int z) {
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public Location getBaseLocation() {
            World w = Bukkit.getWorld(worldName);
            return w != null ? new Location(w, x, y, z) : null;
        }

        public Location getTeleportLocation() {
            World w = Bukkit.getWorld(worldName);
            return w != null ? new Location(w, x + 1.5, y + 1.0, z + 0.5) : null;
        }
    }
}

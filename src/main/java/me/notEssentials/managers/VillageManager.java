package me.notEssentials.managers;

import me.notEssentials.NotEssentials;
import me.notEssentials.utils.VillageNameGenerator;
import me.notEssentials.utils.WaystoneShrineBuilder;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class VillageManager {

    private final NotEssentials plugin;
    private final WaystoneManager waystoneManager;
    private final File file;
    private FileConfiguration config;
    private final Map<String, String> villages = new HashMap<>();
    private final Set<String> usedNames = new HashSet<>();

    public VillageManager(NotEssentials plugin, WaystoneManager waystoneManager) {
        this.plugin = plugin;
        this.waystoneManager = waystoneManager;
        this.file = new File(plugin.getDataFolder(), "villages.yml");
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
        villages.clear();
        usedNames.clear();

        ConfigurationSection section = config.getConfigurationSection("villages");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                String name = section.getString(key + ".name");
                if (name != null && !name.isEmpty()) {
                    villages.put(key, name);
                    usedNames.add(name);
                }
            }
        }
    }

    public String getOrCreateVillage(Location center) {
        String key = toKey(center);
        String existing = villages.get(key);
        if (existing != null) {
            if (!config.contains("villages." + key + ".waystone.x")) {
                Location shrineLoc = WaystoneShrineBuilder.buildAndPlace(center, existing, waystoneManager);
                if (shrineLoc != null) {
                    config.set("villages." + key + ".waystone.x", shrineLoc.getBlockX());
                    config.set("villages." + key + ".waystone.y", shrineLoc.getBlockY());
                    config.set("villages." + key + ".waystone.z", shrineLoc.getBlockZ());
                    save();
                }
            }
            return existing;
        }

        String name = VillageNameGenerator.generateUnique(usedNames);
        villages.put(key, name);
        usedNames.add(name);

        config.set("villages." + key + ".name", name);
        config.set("villages." + key + ".world", center.getWorld().getName());
        config.set("villages." + key + ".x", center.getBlockX());
        config.set("villages." + key + ".z", center.getBlockZ());

        Location shrineLoc = WaystoneShrineBuilder.buildAndPlace(center, name, waystoneManager);
        if (shrineLoc != null) {
            config.set("villages." + key + ".waystone.x", shrineLoc.getBlockX());
            config.set("villages." + key + ".waystone.y", shrineLoc.getBlockY());
            config.set("villages." + key + ".waystone.z", shrineLoc.getBlockZ());
        }
        save();

        return name;
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException ignored) {
        }
    }

    public static String toKey(Location loc) {
        return loc.getWorld().getName() + "_" + loc.getBlockX() + "_" + loc.getBlockZ();
    }
}

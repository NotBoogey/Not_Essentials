package me.notEssentials.listeners;

import me.notEssentials.managers.VillageManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.Registry;
import org.bukkit.StructureType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.generator.structure.Structure;
import org.bukkit.util.StructureSearchResult;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class VillageListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final double VILLAGE_RADIUS_SQUARED = 64.0 * 64.0;

    private final VillageManager villageManager;
    private final Map<UUID, String> currentVillage = new HashMap<>();
    private final List<Structure> customVillageStructures = new ArrayList<>();

    public VillageListener(VillageManager villageManager) {
        this.villageManager = villageManager;
        for (Structure structure : Registry.STRUCTURE) {
            org.bukkit.NamespacedKey key = Registry.STRUCTURE.getKey(structure);
            if (key != null && !"minecraft".equals(key.getNamespace())
                    && key.getKey().toLowerCase(Locale.ROOT).contains("village")) {
                customVillageStructures.add(structure);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getFrom().getChunk().equals(event.getTo().getChunk())) return;

        Player player = event.getPlayer();
        Location to = event.getTo();
        Location center = findNearestVillage(to);

        if (center == null) {
            currentVillage.remove(player.getUniqueId());
            return;
        }

        String villageName = villageManager.getOrCreateVillage(center);
        String previous = currentVillage.put(player.getUniqueId(), villageName);
        if (!villageName.equals(previous)) {
            player.showTitle(Title.title(
                    MM.deserialize("<gradient:#00D4FF:#007BFF>" + villageName + "</gradient>"),
                    MM.deserialize("<gray>A peaceful settlement</gray>"),
                    Title.Times.times(Duration.ofMillis(400), Duration.ofSeconds(2), Duration.ofMillis(600))
            ));
        }
    }

    private Location findNearestVillage(Location to) {
        Location vanilla = to.getWorld().locateNearestStructure(to, StructureType.VILLAGE, 3, false);
        if (vanilla != null && distanceSquaredXZ(to, vanilla) <= VILLAGE_RADIUS_SQUARED) {
            return vanilla;
        }

        Location nearest = null;
        double nearestDistSq = VILLAGE_RADIUS_SQUARED;
        for (Structure structure : customVillageStructures) {
            StructureSearchResult result = to.getWorld().locateNearestStructure(to, structure, 3, false);
            if (result == null) continue;
            Location loc = result.getLocation();
            double distSq = distanceSquaredXZ(to, loc);
            if (distSq <= nearestDistSq) {
                nearestDistSq = distSq;
                nearest = loc;
            }
        }
        return nearest;
    }

    private static double distanceSquaredXZ(Location a, Location b) {
        double dx = a.getX() - b.getX();
        double dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        currentVillage.remove(event.getPlayer().getUniqueId());
    }
}

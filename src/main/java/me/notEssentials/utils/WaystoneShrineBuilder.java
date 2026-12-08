package me.notEssentials.utils;

import me.notEssentials.managers.WaystoneManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public final class WaystoneShrineBuilder {

    private static final String PILLAR_TAG = "ne_waystone_pillar";

    private WaystoneShrineBuilder() {
    }

    public static Location buildAndPlace(Location center, String villageName, WaystoneManager waystoneManager) {
        World world = center.getWorld();
        if (world == null) return null;

        Location shrineLoc = findFlatSpot(world, center.getBlockX(), center.getBlockZ());
        if (shrineLoc == null) return null;

        WaystoneManager.Waystone ws = waystoneManager.createWaystone(villageName, shrineLoc);
        return ws.getBaseLocation();
    }

    public static void buildAt(Location base) {
        World world = base.getWorld();
        if (world == null) return;

        int cx = base.getBlockX();
        int cy = base.getBlockY();
        int cz = base.getBlockZ();

        removeNearbyPillarDisplays(world, cx, cy, cz);

        // 3x3 base: Polished Andesite center, Chiseled Stone Brick corners, inward Stone Brick Stairs on sides
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = cy + 1; y <= cy + 4; y++) {
                    world.getBlockAt(cx + dx, y, cz + dz).setType(Material.AIR, false);
                }

                Block baseBlock = world.getBlockAt(cx + dx, cy, cz + dz);
                if (dx == 0 && dz == 0) {
                    baseBlock.setType(Material.POLISHED_ANDESITE, false);
                } else if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                    baseBlock.setType(Material.CHISELED_STONE_BRICKS, false);
                } else {
                    baseBlock.setType(Material.STONE_BRICK_STAIRS, false);
                    if (baseBlock.getBlockData() instanceof Stairs stairs) {
                        stairs.setFacing(getInwardFacing(dx, dz));
                        baseBlock.setBlockData(stairs, false);
                    }
                }
            }
        }

        // 5-part Waystones-mod-style BlockDisplay obelisk + Interaction hitbox
        spawnDisplay(world, cx + 0.05, cy + 1.0, cz + 0.05, Material.POLISHED_ANDESITE, 0.9f, 0.2f, 0.9f);
        spawnDisplay(world, cx + 0.15, cy + 1.2, cz + 0.15, Material.POLISHED_ANDESITE, 0.7f, 0.2f, 0.7f);
        spawnDisplay(world, cx + 0.225, cy + 1.4, cz + 0.225, Material.POLISHED_ANDESITE, 0.55f, 1.1f, 0.55f);
        spawnDisplay(world, cx + 0.125, cy + 2.5, cz + 0.125, Material.POLISHED_ANDESITE, 0.75f, 0.2f, 0.75f);
        spawnDisplay(world, cx + 0.25, cy + 2.7, cz + 0.25, Material.POLISHED_ANDESITE, 0.5f, 0.15f, 0.5f);

        world.spawn(new Location(world, cx + 0.5, cy + 1.0, cz + 0.5), Interaction.class, interaction -> {
            interaction.setInteractionWidth(0.6f);
            interaction.setInteractionHeight(1.85f);
            interaction.setResponsive(true);
            interaction.addScoreboardTag(PILLAR_TAG);
            interaction.setPersistent(true);
        });
    }

    private static void spawnDisplay(World world, double x, double y, double z, Material mat, float sx, float sy, float sz) {
        world.spawn(new Location(world, x, y, z), BlockDisplay.class, display -> {
            display.setBlock(Bukkit.createBlockData(mat));
            display.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 0f, 1f),
                    new Vector3f(sx, sy, sz),
                    new AxisAngle4f(0f, 0f, 0f, 1f)
            ));
            display.addScoreboardTag(PILLAR_TAG);
            display.setPersistent(true);
        });
    }

    public static void removeStructure(Location base) {
        World world = base.getWorld();
        if (world == null) return;

        int cx = base.getBlockX();
        int cy = base.getBlockY();
        int cz = base.getBlockZ();

        removeNearbyPillarDisplays(world, cx, cy, cz);

        for (int y = cy + 4; y >= cy + 1; y--) {
            world.getBlockAt(cx, y, cz).setType(Material.AIR, false);
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.getBlockAt(cx + dx, cy, cz + dz).setType(Material.AIR, false);
            }
        }
    }

    private static void removeNearbyPillarDisplays(World world, int cx, int cy, int cz) {
        Location center = new Location(world, cx + 0.5, cy + 1.5, cz + 0.5);
        for (Entity entity : world.getNearbyEntities(center, 2.0, 2.0, 2.0)) {
            if ((entity instanceof BlockDisplay || entity instanceof Interaction)
                    && entity.getScoreboardTags().contains(PILLAR_TAG)) {
                entity.remove();
            }
        }
    }

    private static BlockFace getInwardFacing(int dx, int dz) {
        if (dx == -1) return BlockFace.EAST;
        if (dx == 1) return BlockFace.WEST;
        if (dz == -1) return BlockFace.SOUTH;
        return BlockFace.NORTH;
    }

    private static Location findFlatSpot(World world, int centerX, int centerZ) {
        for (int radius = 8; radius <= 28; radius += 2) {
            for (int dx = -radius; dx <= radius; dx += 3) {
                for (int dz = -radius; dz <= radius; dz += 3) {
                    int x = centerX + dx;
                    int z = centerZ + dz;
                    int y = world.getHighestBlockYAt(x, z);
                    if (isFlat3x3(world, x, y, z)) {
                        return new Location(world, x, y, z);
                    }
                }
            }
        }
        return null;
    }

    private static boolean isFlat3x3(World world, int cx, int cy, int cz) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int y = world.getHighestBlockYAt(cx + dx, cz + dz);
                if (Math.abs(y - cy) > 1) return false;
                if (!isValidGround(world.getBlockAt(cx + dx, y, cz + dz).getType())) return false;
            }
        }
        return true;
    }

    private static boolean isValidGround(Material type) {
        return type.isSolid()
                && !type.name().endsWith("_LEAVES")
                && type != Material.WATER
                && type != Material.LAVA;
    }
}

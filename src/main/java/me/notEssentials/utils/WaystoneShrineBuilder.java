package me.notEssentials.utils;

import me.notEssentials.managers.WaystoneManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.net.URI;
import java.util.UUID;

public final class WaystoneShrineBuilder {

    private static final String PILLAR_TAG = "ne_waystone_pillar";
    private static final String ACTIVE_TAG = "ne_waystone_active";
    private static final String INACTIVE_TAG = "ne_waystone_inactive";
    private static final String INACTIVE_TEXTURE = "http://textures.minecraft.net/texture/ed0f1599e754954cd1106a0869786c667133a9cbce710f4a64332fb3efee54f6";
    private static final String ACTIVE_TEXTURE = "http://textures.minecraft.net/texture/8686d96ad8e58a86a5a28326c99fde9d4981e46c09eae51e7a986190cd36b0f";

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

        // 3x3 base: Polished Andesite center, Chiseled Stone Brick corners, Stone Bricks sides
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
                    baseBlock.setType(Material.STONE_BRICKS, false);
                }
            }
        }

        // Outer climbable stairs at cy: 3 STONE_BRICK_STAIRS on each of the 4 outer sides
        for (int i = -1; i <= 1; i++) {
            setStair(world.getBlockAt(cx - 2, cy, cz + i), BlockFace.EAST);
            setStair(world.getBlockAt(cx + 2, cy, cz + i), BlockFace.WEST);
            setStair(world.getBlockAt(cx + i, cy, cz - 2), BlockFace.SOUTH);
            setStair(world.getBlockAt(cx + i, cy, cz + 2), BlockFace.NORTH);
        }

        // 4-block-tall corner pillars (cy..cy+4) of POLISHED_ANDESITE at outer corners (cx±2, cz±2)
        for (int dx : new int[]{-2, 2}) {
            for (int dz : new int[]{-2, 2}) {
                for (int y = cy; y <= cy + 4; y++) {
                    world.getBlockAt(cx + dx, y, cz + dz).setType(Material.POLISHED_ANDESITE, false);
                }
            }
        }

        // Connect outer corner pillars at cy+4 along the outer perimeter (dx=±2 or dz=±2)
        for (int i = -1; i <= 1; i++) {
            world.getBlockAt(cx - 2, cy + 4, cz + i).setType(i == 0 ? Material.MOSSY_STONE_BRICKS : Material.STONE_BRICKS, false);
            world.getBlockAt(cx + 2, cy + 4, cz + i).setType(i == 0 ? Material.STONE_BRICKS : Material.MOSSY_STONE_BRICKS, false);
            world.getBlockAt(cx + i, cy + 4, cz - 2).setType(i == 0 ? Material.MOSSY_STONE_BRICKS : Material.STONE_BRICKS, false);
            world.getBlockAt(cx + i, cy + 4, cz + 2).setType(i == 0 ? Material.STONE_BRICKS : Material.MOSSY_STONE_BRICKS, false);
        }

        // Solid collision without block outlines (invisible scaled Shulkers)
        spawnCollisionShulker(world, cx + 0.5, cy + 1.0, cz + 0.5);
        spawnCollisionShulker(world, cx + 0.5, cy + 2.0, cz + 0.5);

        // 8-part Waystones-mod-style obelisk: 3-step base, dual PLAYER_HEAD middle, 3-step overhanging top
        spawnBlockDisplay(world, cx + 0.025, cy + 1.0, cz + 0.025, 0.95f, 0.25f, 0.95f, Material.POLISHED_ANDESITE);
        spawnBlockDisplay(world, cx + 0.11, cy + 1.25, cz + 0.11, 0.78f, 0.15f, 0.78f, Material.POLISHED_ANDESITE);
        spawnBlockDisplay(world, cx + 0.19, cy + 1.40, cz + 0.19, 0.62f, 0.12f, 0.62f, Material.POLISHED_ANDESITE);

        Plugin cfgPlugin = org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(WaystoneShrineBuilder.class);
        String inactiveUrl = cfgPlugin.getConfig().getString("waystones.inactive-texture", INACTIVE_TEXTURE);
        String activeUrl = cfgPlugin.getConfig().getString("waystones.active-texture", ACTIVE_TEXTURE);
        spawnHeadDisplay(world, cx + 0.5, cy + 1.91, cz + 0.5, inactiveUrl, INACTIVE_TAG);
        spawnHeadDisplay(world, cx + 0.5, cy + 1.91, cz + 0.5, activeUrl, ACTIVE_TAG);

        spawnBlockDisplay(world, cx + 0.075, cy + 2.42, cz + 0.075, 0.85f, 0.15f, 0.85f, Material.POLISHED_ANDESITE);
        spawnBlockDisplay(world, cx + 0.175, cy + 2.57, cz + 0.175, 0.65f, 0.12f, 0.65f, Material.POLISHED_ANDESITE);
        spawnBlockDisplay(world, cx + 0.275, cy + 2.69, cz + 0.275, 0.45f, 0.12f, 0.45f, Material.POLISHED_ANDESITE);

        world.spawn(new Location(world, cx + 0.5, cy + 1.0, cz + 0.5), Interaction.class, interaction -> {
            interaction.setInteractionWidth(0.6f);
            interaction.setInteractionHeight(1.85f);
            interaction.setResponsive(true);
            interaction.addScoreboardTag(PILLAR_TAG);
            interaction.setPersistent(true);
        });

        Plugin plugin = org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(WaystoneShrineBuilder.class);
        for (Player p : world.getPlayers()) {
            if (p.getLocation().distanceSquared(new Location(world, cx + 0.5, cy + 1.0, cz + 0.5)) <= 48 * 48) {
                for (Entity entity : world.getNearbyEntities(new Location(world, cx + 0.5, cy + 1.5, cz + 0.5), 1.5, 2.0, 1.5)) {
                    if (!(entity instanceof ItemDisplay display)) continue;
                    if (display.getScoreboardTags().contains(ACTIVE_TAG)) {
                        p.hideEntity(plugin, display);
                    } else if (display.getScoreboardTags().contains(INACTIVE_TAG)) {
                        p.showEntity(plugin, display);
                    }
                }
            }
        }
    }

    private static void setStair(Block block, BlockFace facing) {
        block.setType(Material.STONE_BRICK_STAIRS, false);
        if (block.getBlockData() instanceof Stairs stairs) {
            stairs.setFacing(facing);
            block.setBlockData(stairs, false);
        }
    }

    private static void spawnBlockDisplay(World world, double x, double y, double z,
                                          float sx, float sy, float sz, Material material) {
        world.spawn(new Location(world, x, y, z), BlockDisplay.class, display -> {
            display.setBlock(material.createBlockData());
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

    private static void spawnHeadDisplay(World world, double x, double y, double z, String textureUrl, String stateTag) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (head.getItemMeta() instanceof SkullMeta meta) {
            try {
                PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID());
                PlayerTextures textures = profile.getTextures();
                textures.setSkin(URI.create(textureUrl).toURL());
                profile.setTextures(textures);
                meta.setOwnerProfile(profile);
                head.setItemMeta(meta);
            } catch (Exception ignored) {
            }
        }

        world.spawn(new Location(world, x, y, z), ItemDisplay.class, display -> {
            display.setItemStack(head);
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            display.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 0f, 1f),
                    new Vector3f(1.1f, 2.1f, 1.1f),
                    new AxisAngle4f(0f, 0f, 0f, 1f)
            ));
            display.addScoreboardTag(PILLAR_TAG);
            display.addScoreboardTag(stateTag);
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

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = cy + 4; y >= cy; y--) {
                    world.getBlockAt(cx + dx, y, cz + dz).setType(Material.AIR, false);
                }
            }
        }

        for (int i = -1; i <= 1; i++) {
            world.getBlockAt(cx - 2, cy, cz + i).setType(Material.AIR, false);
            world.getBlockAt(cx + 2, cy, cz + i).setType(Material.AIR, false);
            world.getBlockAt(cx + i, cy, cz - 2).setType(Material.AIR, false);
            world.getBlockAt(cx + i, cy, cz + 2).setType(Material.AIR, false);

            world.getBlockAt(cx - 2, cy + 4, cz + i).setType(Material.AIR, false);
            world.getBlockAt(cx + 2, cy + 4, cz + i).setType(Material.AIR, false);
            world.getBlockAt(cx + i, cy + 4, cz - 2).setType(Material.AIR, false);
            world.getBlockAt(cx + i, cy + 4, cz + 2).setType(Material.AIR, false);
        }

        for (int dx : new int[]{-2, 2}) {
            for (int dz : new int[]{-2, 2}) {
                for (int y = cy + 4; y >= cy; y--) {
                    world.getBlockAt(cx + dx, y, cz + dz).setType(Material.AIR, false);
                }
            }
        }
    }

    private static void spawnCollisionShulker(World world, double x, double y, double z) {
        world.spawn(new Location(world, x, y, z), Shulker.class, shulker -> {
            shulker.setAI(false);
            shulker.setSilent(true);
            shulker.setInvulnerable(true);
            shulker.setInvisible(true);
            shulker.setPersistent(true);
            AttributeInstance scale = shulker.getAttribute(Attribute.SCALE);
            if (scale != null) {
                scale.setBaseValue(0.65);
            }
            shulker.addScoreboardTag(PILLAR_TAG);
        });
    }

    private static void removeNearbyPillarDisplays(World world, int cx, int cy, int cz) {
        Location center = new Location(world, cx + 0.5, cy + 1.5, cz + 0.5);
        for (Entity entity : world.getNearbyEntities(center, 2.5, 2.5, 2.5)) {
            if ((entity instanceof BlockDisplay || entity instanceof ItemDisplay || entity instanceof Interaction || entity instanceof Shulker)
                    && entity.getScoreboardTags().contains(PILLAR_TAG)) {
                entity.remove();
            }
        }
    }

    public static void updateVisibilityForPlayer(Plugin plugin, Player player, WaystoneManager manager) {
        for (Entity entity : player.getNearbyEntities(48, 48, 48)) {
            if (!(entity instanceof ItemDisplay display)) continue;
            boolean isActive = display.getScoreboardTags().contains(ACTIVE_TAG);
            boolean isInactive = display.getScoreboardTags().contains(INACTIVE_TAG);
            if (!isActive && !isInactive) continue;

            Location loc = display.getLocation();
            Block baseBlock = loc.getWorld().getBlockAt(loc.getBlockX(), loc.getBlockY() - 1, loc.getBlockZ());
            WaystoneManager.Waystone ws = manager.getWaystoneAt(baseBlock);
            if (ws == null) continue;

            boolean unlocked = manager.isUnlocked(player, ws);
            if (isActive) {
                if (unlocked) player.showEntity(plugin, display);
                else player.hideEntity(plugin, display);
            } else {
                if (unlocked) player.hideEntity(plugin, display);
                else player.showEntity(plugin, display);
            }
        }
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

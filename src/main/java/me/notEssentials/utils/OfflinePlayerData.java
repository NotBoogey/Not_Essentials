package me.notEssentials.utils;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.NBTCompoundList;
import de.tr7zw.changeme.nbtapi.NBTContainer;
import de.tr7zw.changeme.nbtapi.NBTFile;
import de.tr7zw.changeme.nbtapi.NBTList;
import de.tr7zw.changeme.nbtapi.iface.ReadWriteNBT;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class OfflinePlayerData {

    private OfflinePlayerData() {
    }

    public static File getDataFile(UUID uuid) {
        World mainWorld = Bukkit.getWorlds().get(0);
        return new File(new File(mainWorld.getWorldFolder(), "playerdata"), uuid.toString() + ".dat");
    }

    public static float getHealth(UUID uuid) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            return nbt.getFloat("Health");
        } catch (IOException e) {
            return 20.0f;
        }
    }

    public static void setHealth(UUID uuid, float health) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            nbt.setFloat("Health", health);
            nbt.save();
        } catch (IOException ignored) {
        }
    }

    public static int getFood(UUID uuid) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            return nbt.getInteger("foodLevel");
        } catch (IOException e) {
            return 20;
        }
    }

    public static void setFood(UUID uuid, int foodLevel, float saturation) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            nbt.setInteger("foodLevel", foodLevel);
            nbt.setFloat("foodSaturationLevel", saturation);
            nbt.save();
        } catch (IOException ignored) {
        }
    }

    public static GameMode getGameMode(UUID uuid) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            int type = nbt.getInteger("playerGameType");
            return switch (type) {
                case 1 -> GameMode.CREATIVE;
                case 2 -> GameMode.ADVENTURE;
                case 3 -> GameMode.SPECTATOR;
                default -> GameMode.SURVIVAL;
            };
        } catch (IOException e) {
            return GameMode.SURVIVAL;
        }
    }

    public static void setGameMode(UUID uuid, GameMode gm) {
        int type = switch (gm) {
            case SURVIVAL -> 0;
            case CREATIVE -> 1;
            case ADVENTURE -> 2;
            case SPECTATOR -> 3;
        };
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            nbt.setInteger("playerGameType", type);
            nbt.save();
        } catch (IOException ignored) {
        }
    }

    public static int getXpLevel(UUID uuid) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            return nbt.getInteger("XpLevel");
        } catch (IOException e) {
            return 0;
        }
    }

    public static void setXpLevel(UUID uuid, int level) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            nbt.setInteger("XpLevel", Math.max(0, level));
            nbt.save();
        } catch (IOException ignored) {
        }
    }

    public static String getLastLocationText(UUID uuid) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            String dim = nbt.getString("Dimension");
            String worldName = switch (dim) {
                case "minecraft:overworld" -> "Overworld";
                case "minecraft:the_nether" -> "Nether";
                case "minecraft:the_end" -> "The End";
                default -> dim.isEmpty() ? "Unknown" : dim;
            };
            NBTList<Double> pos = nbt.getDoubleList("Pos");
            if (pos.size() >= 3) {
                int x = (int) Math.floor(pos.get(0));
                int y = (int) Math.floor(pos.get(1));
                int z = (int) Math.floor(pos.get(2));
                return "<white>" + worldName + "</white> <dark_gray>|</dark_gray> <aqua>" + x + ", " + y + ", " + z + "</aqua>";
            }
            return "<white>" + worldName + "</white>";
        } catch (IOException e) {
            return "<gray>Unavailable</gray>";
        }
    }

    public static ItemStack[] getMainInventory(UUID uuid) {
        ItemStack[] contents = new ItemStack[41]; // 0-35 main, 36-39 armor, 40 offhand
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            NBTCompoundList invList = nbt.getCompoundList("Inventory");
            for (ReadWriteNBT itemNbt : invList) {
                byte slot = itemNbt.getByte("Slot");
                ItemStack item = NBT.itemStackFromNBT(itemNbt);
                if (slot >= 0 && slot < 36) {
                    contents[slot] = item;
                } else if (slot >= 100 && slot <= 103) {
                    contents[36 + (slot - 100)] = item;
                } else if (slot == -106) {
                    contents[40] = item;
                }
            }
        } catch (IOException ignored) {
        }
        return contents;
    }

    public static void setMainInventory(UUID uuid, ItemStack[] contents) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            NBTCompoundList invList = nbt.getCompoundList("Inventory");
            invList.clear();

            for (int i = 0; i < 36; i++) {
                addItemToList(invList, contents[i], (byte) i);
            }
            for (int i = 0; i < 4; i++) {
                addItemToList(invList, contents[36 + i], (byte) (100 + i));
            }
            addItemToList(invList, contents[40], (byte) -106);

            nbt.save();
        } catch (IOException ignored) {
        }
    }

    public static ItemStack[] getEnderChest(UUID uuid) {
        ItemStack[] contents = new ItemStack[27];
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            NBTCompoundList ecList = nbt.getCompoundList("EnderItems");
            for (ReadWriteNBT itemNbt : ecList) {
                byte slot = itemNbt.getByte("Slot");
                if (slot >= 0 && slot < 27) {
                    contents[slot] = NBT.itemStackFromNBT(itemNbt);
                }
            }
        } catch (IOException ignored) {
        }
        return contents;
    }

    public static void setEnderChest(UUID uuid, ItemStack[] contents) {
        try {
            NBTFile nbt = new NBTFile(getDataFile(uuid));
            NBTCompoundList ecList = nbt.getCompoundList("EnderItems");
            ecList.clear();

            for (int i = 0; i < 27; i++) {
                addItemToList(ecList, contents[i], (byte) i);
            }

            nbt.save();
        } catch (IOException ignored) {
        }
    }

    private static void addItemToList(NBTCompoundList list, ItemStack item, byte slot) {
        if (item == null || item.getType().isAir()) return;
        ReadWriteNBT itemNbt = NBT.itemStackToNBT(item);
        itemNbt.setByte("Slot", slot);
        list.addCompound(new NBTContainer(itemNbt.toString()));
    }
}

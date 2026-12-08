package me.notEssentials.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility for marking and checking Forbidden ("No Admin Abuse") items.
 */
public final class ForbiddenItemUtil {

    public static final NamespacedKey FORBIDDEN_KEY = new NamespacedKey("notessentials", "forbidden");
    private static final String FORBIDDEN_PLAIN = "⚠ Forbidden";
    private static final Component FORBIDDEN_LORE = MiniMessage.miniMessage()
            .deserialize("<dark_gray>⚠ Forbidden</dark_gray>")
            .decoration(TextDecoration.ITALIC, false)
            .decoration(TextDecoration.BOLD, false);

    private ForbiddenItemUtil() {
    }

    /**
     * Marks an ItemStack as Forbidden in its PersistentDataContainer and ensures
     * its lore contains the Forbidden line.
     */
    public static void markForbidden(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        meta.getPersistentDataContainer().set(FORBIDDEN_KEY, PersistentDataType.BYTE, (byte) 1);
        ensureForbiddenLore(meta);
        item.setItemMeta(meta);
    }

    /**
     * Checks whether an ItemStack is marked Forbidden.
     * If the PDC key is present but the lore line is missing, self-heals the lore.
     */
    public static boolean isForbidden(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        Byte flag = meta.getPersistentDataContainer().get(FORBIDDEN_KEY, PersistentDataType.BYTE);
        if (flag == null || flag != (byte) 1) {
            return false;
        }
        if (ensureForbiddenLore(meta)) {
            item.setItemMeta(meta);
        }
        return true;
    }

    /**
     * Ensures the Forbidden lore line is present on the given ItemMeta.
     *
     * @return true if the lore was modified, false if it was already present.
     */
    private static boolean ensureForbiddenLore(ItemMeta meta) {
        List<Component> existing = meta.lore();
        List<Component> lore = existing == null ? new ArrayList<>() : new ArrayList<>(existing);
        PlainTextComponentSerializer plain = PlainTextComponentSerializer.plainText();
        for (Component line : lore) {
            if (FORBIDDEN_PLAIN.equals(plain.serialize(line))) {
                return false;
            }
        }
        lore.add(FORBIDDEN_LORE);
        meta.lore(lore);
        return true;
    }
}

package lk.vexview.item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import lk.vexview.Main;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Serializes ItemStacks into the {@code ItemData} wire representation.
 */
public final class ItemSerializer {
    public static boolean enabled = true;

    private ItemSerializer() {
    }

    public static ItemStack putNbt(ItemStack itemStack, String key, String value) {
        if (itemStack == null || value == null) {
            return itemStack;
        }
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) {
            return itemStack;
        }
        meta.getPersistentDataContainer().set(
                new NamespacedKey("vexview", key),
                PersistentDataType.STRING, value);
        itemStack.setItemMeta(meta);
        return itemStack;
    }

    public static ItemData serialize(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            throw new IllegalArgumentException("item must be non-empty");
        }
        LinkedHashMap<String, JsonElement> components = new LinkedHashMap<>();
        LinkedHashMap<String, JsonElement> customData = new LinkedHashMap<>();
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            if (meta.hasDisplayName()) {
                components.put("minecraft:custom_name", new JsonPrimitive(meta.getDisplayName()));
            }
            if (meta.hasLore() && meta.getLore() != null) {
                JsonArray lore = new JsonArray();
                for (Object line : meta.getLore()) {
                    lore.add(line == null ? "" : (String) line);
                }
                components.put("minecraft:lore", lore);
            }
            if (!meta.getEnchants().isEmpty()) {
                JsonObject enchants = new JsonObject();
                var entries = new ArrayList<>(meta.getEnchants().entrySet());
                entries.sort((left, right) -> left.getKey().getKey().toString().compareTo(right.getKey().getKey().toString()));
                for (Map.Entry<Enchantment, Integer> entry : entries) {
                    enchants.addProperty(entry.getKey().getKey().toString(), entry.getValue());
                }
                components.put("minecraft:enchantments", enchants);
            }
            if (meta instanceof Damageable && ((Damageable) meta).hasDamage()) {
                components.put("minecraft:damage", new JsonPrimitive(((Damageable) meta).getDamage()));
            }
            var container = meta.getPersistentDataContainer();
            for (NamespacedKey key : container.getKeys()) {
                if (container.has(key, PersistentDataType.STRING)) {
                    customData.put(key.toString(), new JsonPrimitive(container.get(key, PersistentDataType.STRING)));
                    continue;
                }
                if (container.has(key, PersistentDataType.INTEGER)) {
                    customData.put(key.toString(), new JsonPrimitive(container.get(key, PersistentDataType.INTEGER)));
                    continue;
                }
                if (!container.has(key, PersistentDataType.BYTE)) continue;
                JsonObject byteObj = new JsonObject();
                byteObj.addProperty("type", "byte");
                byteObj.addProperty("value", container.get(key, PersistentDataType.BYTE));
                customData.put(key.toString(), byteObj);
            }
        }
        return new ItemData(itemStack.getType().getKey().toString(), itemStack.getAmount(), components, customData);
    }
}

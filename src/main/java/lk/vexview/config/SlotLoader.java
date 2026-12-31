package lk.vexview.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lk.vexview.Main;
import lk.vexview.lang.Lang;
import lk.vexview.gui.components.VexSlot;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

/**
 * Loads slot definitions from {@code slot/<name>.yml}.
 */
public final class SlotLoader {

    private SlotLoader() {
    }

    public static void init() {
        if (!new File(Main.path + "/slot", "apple.yml").exists()) {
            Main.main.saveResource("slot/apple.yml", false);
        }
        YamlConfiguration.loadConfiguration(new File(Main.path + "/slot", "apple.yml"));
    }

    private static FileConfiguration loadConfig(String name) {
        return ComponentConfig.read("slot", name);
    }

    public static List<VexSlot> loadSlots(List<String> names) {
        int index = 0;
        List<VexSlot> slots = new ArrayList<>();
        for (String name : names) {
            FileConfiguration config = loadConfig(name);
            if (config.getKeys(false).isEmpty()) continue;
            ItemStack itemStack;
            try {
                itemStack = new ItemStack(
                        Material.valueOf(config.getString("item.material")),
                        config.getInt("item.amount"),
                        (short) config.getInt("item.durability"));
                var meta = itemStack.getItemMeta();
                meta.setDisplayName(config.getString("item.name"));
                meta.setLore(config.getStringList("item.lore"));
                itemStack.setItemMeta(meta);
            } catch (Exception e) {
                itemStack = new ItemStack(Material.NETHER_BRICK);
                var meta = itemStack.getItemMeta();
                meta.setDisplayName(Lang.ITEM_ERROR);
                itemStack.setItemMeta(meta);
            }
            slots.add(new VexSlot(index, config.getInt("x"), config.getInt("y"), itemStack));
            index++;
        }
        return slots;
    }
}

package lk.vexview.config;

import java.io.File;
import lk.vexview.Main;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads GUI definitions from {@code gui/<name>.yml}.
 */
public final class GuiLoader {

    private GuiLoader() {
    }

    public static void init() {
        if (!new File(Main.path + "/gui", "normal.yml").exists()) {
            Main.main.saveResource("gui/normal.yml", false);
        }
        YamlConfiguration.loadConfiguration(new File(Main.path + "/gui", "normal.yml"));
    }

    public static FileConfiguration loadConfig(String name) {
        return ComponentConfig.read("gui", name);
    }
}

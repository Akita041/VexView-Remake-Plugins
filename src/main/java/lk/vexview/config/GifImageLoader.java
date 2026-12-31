package lk.vexview.config;

import java.io.File;
import lk.vexview.Main;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads gif image definitions from {@code gifimage/<name>.yml}.
 */
public final class GifImageLoader {

    private GifImageLoader() {
    }

    public static void init() {
        YamlConfiguration.loadConfiguration(new File(Main.path + "/gifimage", "example.yml"));
        if (!new File(Main.path + "/gifimage", "example.yml").exists()) {
            Main.main.saveResource("gifimage/example.yml", false);
        }
    }

    public static FileConfiguration loadConfig(String name) {
        return ComponentConfig.read("gifimage", name);
    }
}

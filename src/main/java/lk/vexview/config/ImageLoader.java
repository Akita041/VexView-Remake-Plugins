package lk.vexview.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lk.vexview.Main;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexImage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads image definitions from {@code image/<name>.yml}.
 */
public final class ImageLoader {

    private ImageLoader() {
    }

    public static void init() {
        if (!new File(Main.path + "/image", "example.yml").exists()) {
            Main.main.saveResource("image/example.yml", false);
        }
        YamlConfiguration.loadConfiguration(new File(Main.path + "/image", "example.yml"));
    }

    private static FileConfiguration loadConfig(String name) {
        return ComponentConfig.read("image", name);
    }

    public static List<VexImage> loadImages(List<String> names) {
        List<VexImage> images = new ArrayList<>();
        for (String name : names) {
            FileConfiguration config = loadConfig(name);
            if (config.getKeys(false).isEmpty()) continue;
            VexImage image = new VexImage(
                    config.getString("image"),
                    config.getInt("x"),
                    config.getInt("y"),
                    config.getInt("xshow"),
                    config.getInt("yshow"));
            // 2.6.10 修复：贴图实际宽高（width/high）与显示宽高（xshow/yshow）不一致时分别导入
            if (config.contains("width") || config.contains("high")) {
                image.setImageWidth(config.getInt("width", config.getInt("xshow")));
                image.setImageHeight(config.getInt("high", config.getInt("yshow")));
            }
            String hover = config.getString("hovertext", "");
            if (!hover.isBlank()) {
                image.setHover(new VexHoverText(TextLoader.loadConfig(hover).getStringList("text")));
            }
            images.add(image);
        }
        return images;
    }
}

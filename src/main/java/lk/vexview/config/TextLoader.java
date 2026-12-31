package lk.vexview.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lk.vexview.Main;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexText;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads text definitions from {@code text/<name>.yml}.
 */
public final class TextLoader {

    private TextLoader() {
    }

    public static void init() {
        if (!new File(Main.path + "/text", "text.yml").exists()) {
            Main.main.saveResource("text/text.yml", false);
        }
        YamlConfiguration.loadConfiguration(new File(Main.path + "/text", "text.yml"));
    }

    public static FileConfiguration loadConfig(String name) {
        return ComponentConfig.read("text", name);
    }

    public static List<VexText> loadTexts(List<String> names) {
        List<VexText> texts = new ArrayList<>();
        for (String name : names) {
            FileConfiguration config = loadConfig(name);
            if (config.getKeys(false).isEmpty()) continue;
            int x = config.getInt("x");
            int y = config.getInt("y");
            double scale = config.getDouble("scale");
            List<String> lines = config.getStringList("text");
            if (lines.isEmpty()) continue;
            lines.replaceAll(line -> line.replace("&", "§"));
            int maxLength = 0;
            for (String line : lines) {
                if (line.length() > maxLength) {
                    maxLength = line.length();
                }
            }
            if (config.getString("hovertext") != null && !config.getString("hovertext").equals("")) {
                texts.add(new VexText(x, y, lines, scale <= 0.0 ? 1.0 : scale,
                        new VexHoverText(TextLoader.loadConfig(config.getString("hovertext")).getStringList("text")),
                        maxLength << 3));
                continue;
            }
            texts.add(new VexText(x, y, lines, scale <= 0.0 ? 1.0 : scale));
        }
        return texts;
    }
}

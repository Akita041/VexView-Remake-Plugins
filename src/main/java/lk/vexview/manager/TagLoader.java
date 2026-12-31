package lk.vexview.manager;

import java.io.File;
import lk.vexview.Main;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexGifImageTag;
import lk.vexview.tag.components.VexImageTag;
import lk.vexview.tag.components.VexTag;
import lk.vexview.tag.components.VexTextTag;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads tag definitions from {@code tag/<name>.yml}.
 */
public final class TagLoader {
    private TagLoader() {
    }

    public static void init() {
        if (!new File(Main.path, "tag/default.yml").exists()) {
            Main.main.saveResource("tag/default.yml", false);
        }
    }

    public static VexTag loadTag(String name, float x, float y, float z) {
        YamlConfiguration tag = YamlConfiguration.loadConfiguration(new File(Main.path, "tag/" + name + ".yml"));
        VexTag result = null;
        String id = tag.getString("id");
        String file = tag.getString("file");
        TagDirection direction = new TagDirection(
                (float) tag.getDouble("direction.rotate.x"),
                (float) tag.getDouble("direction.rotate.y"),
                (float) tag.getDouble("direction.rotate.z"),
                tag.getBoolean("direction.for_player"),
                tag.getBoolean("direction.player_can_see"));
        switch (tag.getString("type")) {
            case "IMAGE": {
                YamlConfiguration image = YamlConfiguration.loadConfiguration(new File(Main.path, "image/" + file + ".yml"));
                result = new VexImageTag(id, x, y, z, image.getString("image"),
                        image.getInt("width"), image.getInt("high"),
                        (float) image.getInt("xshow"), (float) image.getInt("yshow"), direction);
                break;
            }
            case "TEXT": {
                YamlConfiguration text = YamlConfiguration.loadConfiguration(new File(Main.path, "text/" + file + ".yml"));
                result = new VexTextTag(id, x, y, z,
                        (String) text.getStringList("text").get(0), tag.getBoolean("text_back"), direction);
                break;
            }
            case "GIF": {
                YamlConfiguration gif = YamlConfiguration.loadConfiguration(new File(Main.path, "gifimage/" + file + ".yml"));
                result = new VexGifImageTag(id, x, y, z, gif.getString("image"),
                        gif.getInt("width"), gif.getInt("high"),
                        (float) gif.getInt("xshow"), (float) gif.getInt("yshow"), direction);
                break;
            }
        }
        return result;
    }
}

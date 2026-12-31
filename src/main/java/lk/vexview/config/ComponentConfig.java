package lk.vexview.config;

import java.io.File;
import lk.vexview.Main;
import org.bukkit.configuration.file.YamlConfiguration;

final class ComponentConfig {
    private ComponentConfig() {}

    static YamlConfiguration read(String folder, String name) {
        var root = new File(Main.path, folder).toPath().toAbsolutePath().normalize();
        var path = root.resolve(name + ".yml").normalize();
        if (!path.startsWith(root) || !path.toFile().isFile()) {
            Main.main.getLogger().warning("找不到配置 " + folder + "/" + name + ".yml");
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(path.toFile());
    }
}

package lk.vexview.manager;

import java.io.File;
import lk.vexview.Main;
import lk.vexview.network.PacketSender;
import lk.vexview.network.packet.PacketPayload;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public final class GameMenuManager {
    private static String content = "NO";

    private GameMenuManager() {}

    public static void init() {
        File file = new File(Main.path, "gamemenu.yml");
        if (!file.exists()) Main.main.saveResource("gamemenu.yml", false);
        var config = YamlConfiguration.loadConfiguration(file);
        content = encode(config.getBoolean("enable"), config.getString("url", "none"),
                config.getString("name", ""), config.getStringList("text"));
    }

    static String encode(boolean enabled, String url, String name, java.util.List<String> lines) {
        if (!enabled) return "NO";
        return "<GameMenu><##>" + url + "<##>" + ChatColor.translateAlternateColorCodes('&', name)
                + "<##>" + ChatColor.translateAlternateColorCodes('&', String.join("<#>", lines));
    }

    public static void sendToPlayer(Player player) {
        PacketSender.send(player, new MenuPacket(content));
    }

    private static final class MenuPacket extends PacketPayload {
        MenuPacket(String data) {
            super("gamemenu", data, "set");
        }
    }
}

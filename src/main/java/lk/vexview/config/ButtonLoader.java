package lk.vexview.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lk.vexview.Main;
import lk.vexview.api.VexViewAPI;
import lk.vexview.manager.PlaceholderUtil;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexHoverText;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads button definitions from {@code button/<name>.yml}.
 */
public final class ButtonLoader {

    private ButtonLoader() {
    }

    public static void init() {
        if (!new File(Main.path + "/button", "test.yml").exists()) {
            Main.main.saveResource("button/test.yml", false);
        }
        YamlConfiguration.loadConfiguration(new File(Main.path + "/button", "test.yml"));
    }

    private static FileConfiguration loadConfig(String name) {
        return ComponentConfig.read("button", name);
    }

    public static List<VexButton> loadButtons(List<String> names) {
        List<VexButton> buttons = new ArrayList<>();
        for (String name : names) {
            FileConfiguration config = loadConfig(name);
            if (config.getKeys(false).isEmpty()) continue;
            VexButton button = new VexButton(
                    config.getInt("id"), config.getString("name", ""),
                    config.getString("url"), config.getString("url2"),
                    config.getInt("x"), config.getInt("y"),
                    config.getInt("width"), config.getInt("high"));
            String hover = config.getString("hovertext", "");
            if (!hover.isBlank()) {
                button.setHover(new VexHoverText(TextLoader.loadConfig(hover).getStringList("text")));
            }
            String clickUrl = config.getString("click_url");
            if (clickUrl != null) button.setWebUrl(clickUrl);
            button.setFunction(player -> {
                if (!player.isOnline()) {
                    return;
                }
                FileConfiguration cfg = loadConfig(name);
                if (cfg == null) {
                    return;
                }
                var view = lk.vexview.network.ActionDispatcher.getGuiView(player);
                List<String> commands = cfg.getStringList("commands");
                boolean asOp = cfg.getBoolean("asop", false);
                boolean close = cfg.getBoolean("close", false);
                String target = cfg.getString("to", null);
                try {
                    for (String cmd : commands) {
                        if (cmd == null || cmd.isEmpty()) continue;
                        cmd = PlaceholderUtil.replacePlaceholders(cmd.replace("%player%", player.getName()), player);
                        if (asOp) {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                        } else {
                            Bukkit.dispatchCommand(player, cmd);
                        }
                    }
                } catch (Exception e) {
                    Bukkit.getConsoleSender().sendMessage("§c[VexView-Remake] Button command failed for player " + player.getName() + ": " + e.getMessage());
                }
                if (close && view != null && view.components().containsValue(button) && view == lk.vexview.network.ActionDispatcher.getGuiView(player)) {
                    lk.vexview.network.PacketSender.send(player, new lk.vexview.network.packet.PacketPayload(
                            "gui", view.viewInstanceId().toString(), "close") {});
                }
                if (target != null && !target.isEmpty() && !"-".equals(target)) {
                    Bukkit.getScheduler().runTask(Main.main, () -> {
                        try {
                            VexViewAPI.openGui(player, target);
                        } catch (Exception e) {
                            Bukkit.getConsoleSender().sendMessage("§c[VexView-Remake] Failed to open GUI '" + target + "' for " + player.getName());
                        }
                    });
                }
            });
            buttons.add(button);
        }
        return buttons;
    }
}

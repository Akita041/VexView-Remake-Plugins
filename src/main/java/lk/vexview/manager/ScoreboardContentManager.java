package lk.vexview.manager;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.Main;
import lk.vexview.config.TextLoader;
import lk.vexview.lang.Lang;
import lk.vexview.gui.components.VexText;
import lk.vexview.scoreboard.VexScoreBoard;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Loads the text pages for each scoreboard group and cycles through them.
 */
public final class ScoreboardContentManager {
    protected static Map<String, List> pages = new ConcurrentHashMap<>();
    protected static Map<String, Integer> pageIndex = new ConcurrentHashMap<>();
    private static boolean failed = false;

    private ScoreboardContentManager() {
    }

    public static void init() {
        ScoreboardManager.worldBoards.values().forEach(name -> {
            if (!ScoreboardManager.scoreboards.containsKey(name)) {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(new File(Main.path, "scoreboard/" + name + ".yml"));
                pages.put(name, TextLoader.loadTexts(config.getStringList("text")));
                if (pages.get(name).isEmpty()) {
                    failed = true;
                    return;
                }
                pageIndex.put(name, 0);
                int change = config.getInt("change");
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        int index = pageIndex.get(name);
                        if (index >= pages.get(name).size() - 1) {
                            pageIndex.put(name, 0);
                            return;
                        }
                        pageIndex.put(name, index + 1);
                    }
                }.runTaskTimerAsynchronously(Main.main, 100L, change);
                ScoreboardManager.scoreboards.put(name, new VexScoreBoard(name, ScoreboardContentManager::getText));
            }
        });
        if (failed) {
            Bukkit.getConsoleSender().sendMessage("§a> §c" + Lang.SCOREBOARD_FAILED);
        }
    }

    private static VexText getText(String name, Player player) {
        return (VexText) pages.get(name).get(pageIndex.get(name));
    }
}

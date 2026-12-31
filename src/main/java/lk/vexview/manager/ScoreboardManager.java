package lk.vexview.manager;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.Main;
import lk.vexview.network.ComponentProjector;
import lk.vexview.network.PacketSender;
import lk.vexview.network.packet.ScoreboardPacket;
import lk.vexview.scoreboard.VexScoreBoard;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/**
 * Manages per-world scoreboards and their refresh cycle.
 */
public final class ScoreboardManager {
    public static FileConfiguration config;
    protected static Map<String, String> worldBoards;
    public static Map<String, VexScoreBoard> scoreboards;
    public static Map<String, String> worldOverrides;
    private static BukkitTask refreshTask;

    static {
        worldBoards = new ConcurrentHashMap<>();
        scoreboards = new ConcurrentHashMap<>();
        worldOverrides = new ConcurrentHashMap<>();
    }

    private ScoreboardManager() {
    }

    public static void load() {
        if (!new File(Main.path, "scoreboard.yml").exists()) {
            Main.main.saveResource("scoreboard.yml", false);
        }
        if (!new File(Main.path, "scoreboard/default.yml").exists()) {
            Main.main.saveResource("scoreboard/default.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(new File(Main.path, "scoreboard.yml"));
        worldBoards.clear();
        config.getStringList("worlds").forEach(entry -> {
            if (entry.split(":").length == 2) {
                worldBoards.put(entry.split(":")[0], entry.split(":")[1]);
            }
        });
    }

    private static void sendToWorld(World world, VexScoreBoard board) {
        for (Player player : world.getPlayers()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("pages", ComponentProjector.serializeText(board.refursh(board.name, player), player));
            PacketSender.send(player, new ScoreboardPacket(obj.toString(), "replace"));
        }
    }

    public static synchronized void startRefresh() {
        cancelRefresh();
        if (config == null || !config.getBoolean("scoreboard", false)) {
            return;
        }
        long refresh = Math.max(1L, config.getLong("refresh"));
        refreshTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (World world : Bukkit.getWorlds()) {
                    if (worldOverrides.containsKey(world.getName())) {
                        sendToWorld(world, scoreboards.get(worldOverrides.get(world.getName())));
                        continue;
                    }
                    if (worldBoards.containsKey(world.getName())) {
                        sendToWorld(world, scoreboards.get(worldBoards.get(world.getName())));
                        continue;
                    }
                    for (Player player : world.getPlayers()) {
                        PacketSender.send(player, new ScoreboardPacket("null", "close"));
                    }
                }
            }
        }.runTaskTimer(Main.main, 0L, refresh);
    }

    public static synchronized void cancelRefresh() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
    }

    public static void sendToPlayer(Player player) {
        boolean enabled = config.getBoolean("scoreboard");
        if (enabled) {
            if (worldOverrides.containsKey(player.getWorld().getName())) {
                var text = scoreboards.get(worldOverrides.get(player.getWorld().getName())).refursh(worldOverrides.get(player.getWorld().getName()), player);
                JsonObject obj = new JsonObject();
                obj.addProperty("pages", ComponentProjector.serializeText(text, player));
                obj.addProperty("image", config.getString("url") + "<&>" + config.getInt("xSize") + "<&>" + config.getInt("ySize")
                        + "<&>" + config.getInt("xShow") + "<&>" + config.getInt("yShow"));
                PacketSender.send(player, new ScoreboardPacket(obj.toString(), "set"));
                return;
            }
            if (worldBoards.containsKey(player.getWorld().getName())) {
                var text = scoreboards.get(worldBoards.get(player.getWorld().getName())).refursh(worldBoards.get(player.getWorld().getName()), player);
                JsonObject obj = new JsonObject();
                obj.addProperty("pages", ComponentProjector.serializeText(text, player));
                obj.addProperty("image", config.getString("url") + "<&>" + config.getInt("xSize") + "<&>" + config.getInt("ySize")
                        + "<&>" + config.getInt("xShow") + "<&>" + config.getInt("yShow"));
                PacketSender.send(player, new ScoreboardPacket(obj.toString(), "set"));
                return;
            }
            PacketSender.send(player, new ScoreboardPacket("null", "close"));
            return;
        }
        PacketSender.send(player, new ScoreboardPacket("null", "close"));
    }
}

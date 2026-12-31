package lk.vexview.listener;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lk.vexview.Main;
import lk.vexview.manager.GameMenuManager;
import lk.vexview.event.VerificationFinishEvent;
import org.bukkit.Bukkit;
import lk.vexview.manager.ScoreboardManager;
import lk.vexview.network.PacketSender;
import lk.vexview.network.packet.VersionPacket;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class VerificationListener implements Listener {
    public static FileConfiguration config;
    static List<Player> pendingPlayers;
    private static List<Player> verifiedPlayers;

    public static void init() {
        if (!new File(Main.path, "verification.yml").exists()) {
            Main.main.saveResource("verification.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(new File(Main.path, "verification.yml"));
    }

    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        pendingPlayers.add(player);
        // 在主线程重试版本请求，验证完成或玩家离线后停止。
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!pendingPlayers.contains(player)) {
                    cancel();
                    return;
                }
                PacketSender.send(player, new VersionPacket("null", "get"));
            }
        }.runTaskTimer(Main.main, (long) (config.getInt("mod_delay") * 20), 20L);
        // 踢人检查（一次性）
        new BukkitRunnable() {
            @Override
            public void run() {
                if (config.getBoolean("no_mod_kick")) {
                    VerificationListener.kickNoMod(player);
                }
            }
        }.runTaskLater(Main.main, (long) (config.getInt("mod_delay") * 20));
    }

    static void kickNoMod(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (pendingPlayers.contains(player)) {
                    player.kickPlayer(config.getString("nomodtext"));
                }
            }
        }.runTaskLater(Main.main, 50L);
    }

    public static void verify(Player player) {
        if (!pendingPlayers.remove(player)) return;
        verifiedPlayers.add(player);
        GameMenuManager.sendToPlayer(player);
        Bukkit.getPluginManager().callEvent(new VerificationFinishEvent(player));
        ScoreboardManager.sendToPlayer(player);
    }

    public static boolean isVerified(Player player) {
        return verifiedPlayers.contains(player);
    }

    public static void refreshMenus() {
        for (Player player : List.copyOf(verifiedPlayers)) {
            if (player.isOnline()) GameMenuManager.sendToPlayer(player);
        }
    }

    @EventHandler
    void onLeft(PlayerQuitEvent event) {
        verifiedPlayers.remove(event.getPlayer());
        pendingPlayers.remove(event.getPlayer());
    }

    @EventHandler
    void onSwitch(PlayerChangedWorldEvent event) {
        ScoreboardManager.sendToPlayer(event.getPlayer());
    }

    static {
        pendingPlayers = new ArrayList<>();
        verifiedPlayers = new ArrayList<>();
    }
}

package lk.vexview.listener;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.Main;
import lk.vexview.api.VexViewAPI;
import lk.vexview.event.VerificationFinishEvent;
import lk.vexview.network.ComponentProjector;
import lk.vexview.network.PacketSender;
import lk.vexview.potions.VexPotion;
import lk.vexview.storage.Database;
import lk.vexview.storage.PotionStore;
import lk.vexview.storage.TagStore;
import lk.vexview.tag.components.VexTag;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class SyncListener implements Listener {
    public static Map<UUID, List<VexTag>> playerTags = new ConcurrentHashMap<>();
    public static Map<World, List<VexTag>> worldTags = new ConcurrentHashMap<>();
    public static Map<UUID, List<VexPotion>> playerPotions = new ConcurrentHashMap<>();

    public static void clear() {
        playerTags.clear();
        worldTags.clear();
        playerPotions.clear();
    }

    @EventHandler
    void onJoin(VerificationFinishEvent event) {
        PacketSender.clearTags(event.getPlayer(), true);
        PacketSender.clearTags(event.getPlayer(), false);
        if (Database.enabled) {
            if (!Bukkit.getPluginManager().isPluginEnabled("AuthMe")) {
                Player player = event.getPlayer();
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        String syncMessage = Database.config.getString("messages.sync");
                        Bukkit.getScheduler().runTask(Main.main, () -> {
                            if (player.isOnline()) {
                                player.sendMessage(syncMessage);
                            }
                        });
                        PotionStore.loadPotions(player);
                        TagStore.loadTags(player);
                        String finishMessage = Database.config.getString("messages.finish");
                        Bukkit.getScheduler().runTask(Main.main, () -> {
                            if (player.isOnline()) {
                                player.sendMessage(finishMessage);
                            }
                        });
                    }
                }.runTaskAsynchronously(Main.main);
                return;
            }
        } else {
            for (UUID uuid : playerTags.keySet()) {
                for (VexTag tag : playerTags.get(uuid)) {
                    PacketSender.sendTag(event.getPlayer(), false,
                            ComponentProjector.projectTag(Bukkit.getOfflinePlayer(uuid).getName(), tag));
                }
            }
            if (worldTags.containsKey(event.getPlayer().getWorld())) {
                for (VexTag tag : worldTags.get(event.getPlayer().getWorld())) {
                    PacketSender.sendTag(event.getPlayer(), true,
                            ComponentProjector.projectTag(event.getPlayer().getWorld().getName(), tag));
                }
            }
            if (playerPotions.containsKey(event.getPlayer().getUniqueId())) {
                playerPotions.get(event.getPlayer().getUniqueId()).forEach(potion -> VexViewAPI.addPlayerVexPotion(event.getPlayer(), potion));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (Database.enabled) {
            Player player = event.getPlayer();
            new BukkitRunnable() {
                @Override
                public void run() {
                    String syncMessage = Database.config.getString("messages.sync");
                    Bukkit.getScheduler().runTask(Main.main, () -> {
                        if (player.isOnline()) {
                            player.sendMessage(syncMessage);
                        }
                    });
                    PotionStore.savePotions(player);
                    TagStore.saveTags(player);
                    String finishMessage = Database.config.getString("messages.finish");
                    Bukkit.getScheduler().runTask(Main.main, () -> {
                        if (player.isOnline()) {
                            player.sendMessage(finishMessage);
                        }
                    });
                }
            }.runTaskAsynchronously(Main.main);
        }
        playerTags.remove(uuid);
        playerPotions.remove(uuid);
    }

    @EventHandler
    void onWorldUnload(WorldUnloadEvent event) {
        worldTags.remove(event.getWorld());
    }

    @EventHandler
    void onChange(PlayerChangedWorldEvent event) {
        PacketSender.clearTags(event.getPlayer(), true);
        if (worldTags.containsKey(event.getPlayer().getWorld())) {
            for (VexTag tag : worldTags.get(event.getPlayer().getWorld())) {
                PacketSender.sendTag(event.getPlayer(), true,
                        ComponentProjector.projectTag(event.getPlayer().getWorld().getName(), tag));
            }
        }
    }
}

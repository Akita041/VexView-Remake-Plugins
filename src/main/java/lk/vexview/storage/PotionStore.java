package lk.vexview.storage;

import java.util.UUID;
import lk.vexview.Main;
import lk.vexview.api.VexViewAPI;
import lk.vexview.listener.SyncListener;
import lk.vexview.potions.VexPotion;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Persists player potions to the database and ticks their duration.
 */
public final class PotionStore {
    private PotionStore() {
    }

    public static void savePotions(Player player) {
        JsonArray array = new JsonArray();
        if (SyncListener.playerPotions.containsKey(player.getUniqueId())) {
            SyncListener.playerPotions.get(player.getUniqueId()).forEach(potion -> array.add(potion.NetCode()));
            Database.insert("uuid", player.getUniqueId().toString(), "potions", array.toString(), "vexview_potions");
            SyncListener.playerPotions.remove(player.getUniqueId());
        }
    }

    public static void loadPotions(Player player) {
        String raw = Database.select("uuid", player.getUniqueId().toString(), "potions", "vexview_potions");
        if (raw != null) {
            JsonArray array = JsonParser.parseString(raw).getAsJsonArray();
            array.forEach(element -> {
                String[] parts = element.getAsString().split("<&>");
                VexViewAPI.addPlayerVexPotion(player, new VexPotion(parts[0], parts[1],
                        Integer.valueOf(parts[2]), Integer.valueOf(parts[3]), Boolean.valueOf(parts[4])));
                Database.delete("uuid", player.getUniqueId().toString(), "vexview_potions");
            });
        }
    }

    public static void startTicker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                SyncListener.playerPotions.forEach((uuid, potions) -> {
                    if (Bukkit.getOfflinePlayer(uuid).isOnline()) {
                        potions.removeIf(potion -> {
                            --potion.duration;
                            return potion.duration <= 0;
                        });
                    }
                });
            }
        }.runTaskTimerAsynchronously(Main.main, 0L, 1L);
    }
}

package lk.vexview.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lk.vexview.Main;
import lk.vexview.gui.components.VexButton;
import lk.vexview.hud.VexButtonShow;
import lk.vexview.hud.VexShow;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

/** Only a button sent to this player and still visible may dispatch its callback. */
public final class HudButtons {
    private record Key(UUID player, String id) {}
    private record Entry(VexButton button, BukkitTask expiry) {}
    private static final Map<Key, Entry> active = new HashMap<>();

    private HudButtons() {}

    public static void sent(Player player, VexShow show) {
        remove(player, show.getID());
        if (show instanceof VexButtonShow button) {
            Key key = new Key(player.getUniqueId(), show.getID());
            BukkitTask expiry = show.getTime() > 0 ? Bukkit.getScheduler().runTaskLater(Main.main,
                    () -> active.remove(key), show.getTime()) : null;
            active.put(key, new Entry(button.getButton(), expiry));
        }
    }

    static VexButton get(Player player, String id) {
        Entry entry = active.get(new Key(player.getUniqueId(), id));
        return entry == null ? null : entry.button();
    }

    static void remove(Player player, String id) {
        Entry old = active.remove(new Key(player.getUniqueId(), id));
        if (old != null && old.expiry() != null) old.expiry().cancel();
    }

    static void clear(UUID owner) {
        active.entrySet().removeIf(entry -> {
            if (owner != null && !owner.equals(entry.getKey().player())) return false;
            if (entry.getValue().expiry() != null) entry.getValue().expiry().cancel();
            return true;
        });
    }
}

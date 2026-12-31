package lk.vexview.manager;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import lk.vexview.Main;
import lk.vexview.inventory.PageInventoryExtra;
import lk.vexview.inventory.VexInventoryExtra;
import lk.vexview.network.ActionDispatcher;
import lk.vexview.network.InventoryProjection;
import lk.vexview.network.PacketSender;
import lk.vexview.gui.components.ExtraComponent;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexSlot;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/**
 * Manages the custom "inventory extra" sidebar (page style and friends).
 */
public final class InventoryManager {
    private static FileConfiguration config;
    private static List<String> styles;
    private static Map<String, Supplier<? extends VexInventoryExtra>> extras;
    private static Map<UUID, List<VexInventoryExtra>> playerExtras;
    private static Map<UUID, UUID> viewIds;
    private static Map<UUID, Long> seqs;
    private static BukkitTask refreshTask;
    public static Map<String, VexButton> buttons;

    static {
        styles = Collections.synchronizedList(new ArrayList<>());
        extras = new ConcurrentHashMap<>();
        playerExtras = new ConcurrentHashMap<>();
        viewIds = new ConcurrentHashMap<>();
        seqs = new ConcurrentHashMap<>();
        buttons = new ConcurrentHashMap<>();
    }

    private InventoryManager() {
    }

    public static void init() {
        if (!new File(Main.path, "inventory/inventory.yml").exists()) {
            Main.main.saveResource("inventory/inventory.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(new File(Main.path, "inventory/inventory.yml"));
        if (!config.contains("style")) {
            Main.main.saveResource("inventory/inventory.yml", true);
            config = YamlConfiguration.loadConfiguration(new File(Main.path, "inventory/inventory.yml"));
        }
        styles = config.getStringList("style");
        playerExtras.clear();
        viewIds.clear();
        seqs.clear();
        if (isEnabled() && styles.contains("page")) {
            PageInventoryExtra.init();
        }
    }

    public static void registerExtra(String name, Supplier<? extends VexInventoryExtra> supplier) {
        extras.put(name, supplier);
    }

    public static boolean isEnabled() {
        return !styles.isEmpty() && !styles.contains("classic");
    }

    public static synchronized void startRefresh() {
        cancelRefresh();
        if (isEnabled()) {
            long refresh = Math.max(1L, config.getLong("refursh"));
            refreshTask = new BukkitRunnable() {
                @Override
                public void run() {
                    Bukkit.getWorlds().forEach(world -> world.getPlayers().forEach(InventoryManager::send));
                }
            }.runTaskTimer(Main.main, 100L, refresh);
        }
    }

    public static synchronized void cancelRefresh() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
    }

    public static void send(Player player) {
        if (player == null || !isEnabled()) {
            return;
        }
        UUID playerId = player.getUniqueId();
        UUID viewId = viewIds.computeIfAbsent(playerId, ignored -> UUID.randomUUID());
        long seq = seqs.merge(playerId, 1L, Long::sum) - 1L;
        if (!playerExtras.containsKey(playerId)) {
            playerExtras.put(playerId, new ArrayList<>());
            extras.forEach((name, supplier) -> {
                if (styles.contains(name)) {
                    playerExtras.get(playerId).add(supplier.get());
                }
            });
        }
        List<VexInventoryExtra> inventoryComponents = playerExtras.get(playerId);
        for (VexInventoryExtra extra : inventoryComponents) {
            extra.init(player);
        }
        String style = styles.contains("page") ? "page" : "inventory";
        int page = "page".equals(style) ? PageInventoryExtra.getPage(player) : 0;
        InventoryProjection projection = InventoryProjection.build(inventoryComponents, viewId, seq, style, page);
        ActionDispatcher.registerProjection(player, projection);
        PacketSender.sendExtra(player, seq == 0L ? "open" : "update", projection.dto());
    }

    public static void onButtonClick(Player player, VexButton button) {
        if (player == null || button == null || !playerExtras.containsKey(player.getUniqueId())) {
            return;
        }
        for (VexInventoryExtra extra : playerExtras.get(player.getUniqueId())) {
            for (ExtraComponent component : extra.getComponents()) {
                if (component != button) continue;
                extra.onButtonClick(player, button);
                return;
            }
        }
    }

    public static void onOpen(Player player) {
        if (!playerExtras.containsKey(player.getUniqueId())) {
            return;
        }
        playerExtras.get(player.getUniqueId()).forEach(extra -> extra.onGuiOpened(player));
    }

    public static void onClose(Player player) {
        if (!playerExtras.containsKey(player.getUniqueId())) {
            return;
        }
        playerExtras.get(player.getUniqueId()).forEach(extra -> extra.onGuiClosed(player));
    }

    public static void onSlotClick(Player player, VexSlot slot) {
        if (player == null || slot == null || !playerExtras.containsKey(player.getUniqueId())) {
            return;
        }
        for (VexInventoryExtra extra : playerExtras.get(player.getUniqueId())) {
            for (ExtraComponent component : extra.getComponents()) {
                if (component != slot) continue;
                extra.onSlotClick(player, slot);
                return;
            }
        }
    }
}

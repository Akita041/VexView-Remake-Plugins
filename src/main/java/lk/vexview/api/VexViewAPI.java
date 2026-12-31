package lk.vexview.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import lk.vexview.Main;
import lk.vexview.VexView;
import lk.vexview.announce.AnnounceType;
import lk.vexview.chat.VexChatChannel;
import lk.vexview.config.ButtonLoader;
import lk.vexview.config.GifImageLoader;
import lk.vexview.config.GuiLoader;
import lk.vexview.config.ImageLoader;
import lk.vexview.config.SlotLoader;
import lk.vexview.config.TextLoader;
import lk.vexview.effects.VexEffect;
import lk.vexview.effects.VexLightning;
import lk.vexview.gui.OpenedVexGui;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.VexInventoryGui;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.expand.VexGifImage;
import lk.vexview.hud.MinecraftHud;
import lk.vexview.hud.VexShow;
import lk.vexview.inventory.VexInventoryExtra;
import lk.vexview.listener.GuiOpenListener;
import lk.vexview.listener.SyncListener;
import lk.vexview.manager.InventoryManager;
import lk.vexview.manager.PlaceholderUtil;
import lk.vexview.manager.ScoreboardManager;
import lk.vexview.network.ActionDispatcher;
import lk.vexview.network.ChatManager;
import lk.vexview.network.ComponentProjector;
import lk.vexview.network.GuiProjection;
import lk.vexview.network.PacketSender;
import lk.vexview.network.packet.AnnouncePacket;
import lk.vexview.network.packet.EffectPacket;
import lk.vexview.network.packet.FlowViewPacket;
import lk.vexview.network.packet.PotionPacket;
import lk.vexview.potions.VexPotion;
import lk.vexview.scoreboard.VexScoreBoard;
import lk.vexview.tag.components.VexTag;
import lk.vexview.thread.MainThreadGuard;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class VexViewAPI {
    private static final MainThreadGuard mainThreadGuard = MainThreadGuard.create();

    public VexViewAPI() {
    }

    public static void openGui(Player player, VexGui gui) {
        runOnMainThread("gui.open", () -> openGuiInternal(player, gui));
    }

    public static void openGui(Player player, String name) {
        runOnMainThread("gui.open", () -> {
            var guiConfig = GuiLoader.loadConfig(name);
            if (guiConfig.getKeys(false).isEmpty()) return;
            VexGui gui = new VexGui(
                    guiConfig.getString("gui"),
                    guiConfig.getInt("x"),
                    guiConfig.getInt("y"),
                    guiConfig.getInt("width"),
                    guiConfig.getInt("high"));
            gui.addAllComponents(ImageLoader.loadImages(guiConfig.getStringList("image")));
            List<VexGifImage> gifImages = new ArrayList<>();
            for (String gifName : guiConfig.getStringList("gifimage")) {
                var config = GifImageLoader.loadConfig(gifName);
                if (config.getKeys(false).isEmpty()) continue;
                VexGifImage gif = new VexGifImage(config.getString("image"),
                        config.getInt("x"), config.getInt("y"),
                        config.getInt("xshow"), config.getInt("yshow"), 0);
                if (config.contains("width") || config.contains("high")) {
                    gif.setImageWidth(config.getInt("width", config.getInt("xshow")));
                    gif.setImageHeight(config.getInt("high", config.getInt("yshow")));
                }
                String hover = config.getString("hovertext", "");
                if (!hover.isBlank()) {
                    gif.setHover(new VexHoverText(TextLoader.loadConfig(hover).getStringList("text")));
                }
                gifImages.add(gif);
            }
            gui.addAllComponents(gifImages);
            gui.addAllComponents(ButtonLoader.loadButtons(guiConfig.getStringList("buttons")));
            gui.addAllComponents(TextLoader.loadTexts(guiConfig.getStringList("text")));
            gui.addAllComponents(SlotLoader.loadSlots(guiConfig.getStringList("slot")));
            openGuiInternal(player, gui);
        });
    }

    private static void openGuiInternal(Player player, VexGui gui) {
        mainThreadGuard.assertMainThread("gui.open");
        if (player == null || gui == null) {
            return;
        }
        ActionDispatcher.closeGui(player);
        if (gui instanceof VexInventoryGui) {
            gui = ((VexInventoryGui) gui).clone();
        }
        GuiProjection projection = ComponentProjector.projectGui(gui, player);
        ActionDispatcher.registerGui(player, projection);
        GuiOpenListener.pendingGuis.put(player, gui);
        GuiOpenListener.openGuis.put(player, gui);
        PacketSender.sendGui(player, projection.data());
    }

    private static void runOnMainThread(String operation, Runnable action) {
        if (mainThreadGuard.isMainThread()) {
            mainThreadGuard.runOnMainThread(operation, action);
            return;
        }
        if (Main.main == null) {
            throw new IllegalStateException(operation + " cannot be scheduled before plugin enable");
        }
        Bukkit.getScheduler().runTask(Main.main, () -> mainThreadGuard.runOnMainThread(operation, action));
    }

    public static void shutdown() {
        GuiOpenListener.clear();
        ActionDispatcher.shutdown();
        SyncListener.clear();
    }

    public static void sendHUD(Player player, VexShow show) {
        if (show == null) {
            return;
        }
        runOnMainThread("hud.send", () -> {
            if (player == null || !player.isOnline()) return;
            PacketSender.sendHud(player, ComponentProjector.projectHud(show, null, null));
            lk.vexview.network.HudButtons.sent(player, show);
        });
    }

    public static void sendHUD(Player player, VexShow show, double x, double y) {
        if (show == null) {
            return;
        }
        if (!Double.isFinite(x) || x < 0.0 || x > 1.0) {
            Bukkit.getConsoleSender().sendMessage("HUD的x相对布局大小必须在 0~1 之间");
            return;
        }
        if (!Double.isFinite(y) || y < 0.0 || y > 1.0) {
            Bukkit.getConsoleSender().sendMessage("HUD的y相对布局大小必须在 0~1 之间");
            return;
        }
        runOnMainThread("hud.send", () -> {
            if (player == null || !player.isOnline()) return;
            PacketSender.sendHud(player, ComponentProjector.projectHud(show, x, y));
            lk.vexview.network.HudButtons.sent(player, show);
        });
    }

    public static void addPlayerTag(Player player, VexTag tag) {
        if (SyncListener.playerTags.containsKey(player.getUniqueId())) {
            SyncListener.playerTags.get(player.getUniqueId()).forEach(existing -> {
                if (existing.id.equals(tag.id)) {
                    SyncListener.playerTags.get(player.getUniqueId()).remove(existing);
                    SyncListener.playerTags.get(player.getUniqueId()).add(tag);
                }
            });
            if (!SyncListener.playerTags.get(player.getUniqueId()).contains(tag)) {
                SyncListener.playerTags.get(player.getUniqueId()).add(tag);
            }
        } else {
            SyncListener.playerTags.put(player.getUniqueId(), new CopyOnWriteArrayList<>(Arrays.asList(tag)));
        }
        for (World world : Bukkit.getWorlds()) {
            for (Player other : world.getPlayers()) {
                PacketSender.sendTag(other, false, ComponentProjector.projectTag(player.getName(), tag));
            }
        }
    }

    public static void addWorldTag(World world, VexTag tag) {
        if (SyncListener.worldTags.containsKey(world)) {
            SyncListener.worldTags.get(world).forEach(existing -> {
                if (existing.id.equals(tag.id)) {
                    SyncListener.worldTags.get(world).remove(existing);
                    SyncListener.worldTags.get(world).add(tag);
                }
            });
            if (!SyncListener.worldTags.get(world).contains(tag)) {
                SyncListener.worldTags.get(world).add(tag);
            }
        } else {
            SyncListener.worldTags.put(world, new CopyOnWriteArrayList<>(Arrays.asList(tag)));
        }
        for (Player player : world.getPlayers()) {
            PacketSender.sendTag(player, true, ComponentProjector.projectTag(world.getName(), tag));
        }
    }

    public static void removePlayerTag(Player player, String id) {
        if (SyncListener.playerTags.containsKey(player.getUniqueId())) {
            for (VexTag tag : SyncListener.playerTags.get(player.getUniqueId())) {
                if (!tag.id.equals(id)) continue;
                SyncListener.playerTags.get(player.getUniqueId()).remove(tag);
                for (World world : Bukkit.getWorlds()) {
                    for (Player other : world.getPlayers()) {
                        PacketSender.removeTag(other, false, player.getName(), id);
                    }
                }
            }
        }
    }

    @Deprecated
    public static void removePlayerTag(Player player, int id) {
        removePlayerTag(player, "" + id);
    }

    @Deprecated
    public static void removePlayerTag(Player player, Object id) {
        removePlayerTag(player, id.toString());
    }

    public static void removeWorldTag(World world, String id) {
        if (SyncListener.worldTags.containsKey(world)) {
            for (VexTag tag : SyncListener.worldTags.get(world)) {
                if (!tag.id.equals(id)) continue;
                SyncListener.worldTags.get(world).remove(tag);
                for (Player player : world.getPlayers()) {
                    PacketSender.removeTag(player, true, world.getName(), id);
                }
            }
        }
    }

    @Deprecated
    public static void removeWorldTag(World world, int id) {
        removeWorldTag(world, "" + id);
    }

    @Deprecated
    public static void removeWorldTag(World world, Object id) {
        removeWorldTag(world, id.toString());
    }

    public static List<VexTag> getPlayerTags(Player player) {
        return SyncListener.playerTags.get(player.getUniqueId());
    }

    public static List<VexTag> getWorldTags(World world) {
        return SyncListener.worldTags.get(world);
    }

    @Deprecated
    public static void removeHUD(Player player, int id) {
        removeHUD(player, Integer.toString(id));
    }

    public static void removeHUD(Player player, Object id) {
        runOnMainThread("hud.remove", () -> PacketSender.removeHud(player, String.valueOf(id)));
    }

    public static OpenedVexGui getPlayerCurrentGui(Player player) {
        if (GuiOpenListener.openGuis.containsKey(player) && GuiOpenListener.openGuis.get(player) != null) {
            return new OpenedVexGui(GuiOpenListener.openGuis.get(player), player);
        }
        return null;
    }

    public static VexView getVexView() {
        return VexView.getInstance();
    }

    public static void setMinecraftHudVisible(MinecraftHud hud, boolean visible, Player player) {
        PacketSender.setMinecraftHud(player, hud.toString(), visible);
    }

    public static void spawnVexEffect(Location location, VexEffect effect) {
        if (!(effect instanceof VexLightning)) {
            Bukkit.getLogger().warning("[VexView-Remake] 未支持的特效类型: " + effect.getClass().getName());
            return;
        }
        EffectPacket packet = new EffectPacket(effect.local(location.getX(), location.getY(), location.getZ()).NetCode(), "lightning");
        for (Player player : location.getWorld().getPlayers()) {
            PacketSender.send(player, packet);
        }
    }

    public static void addPlayerVexPotion(Player player, VexPotion potion) {
        if (SyncListener.playerPotions.containsKey(player.getUniqueId())) {
            SyncListener.playerPotions.get(player.getUniqueId()).removeIf(existing -> existing.name.equals(potion.name));
            SyncListener.playerPotions.get(player.getUniqueId()).add(potion);
        } else {
            SyncListener.playerPotions.put(player.getUniqueId(), new CopyOnWriteArrayList<>());
            SyncListener.playerPotions.get(player.getUniqueId()).add(potion);
        }
        PacketSender.send(player, new PotionPacket(potion.NetCode(), ""));
    }

    public static VexPotion getPlayerVexPotion(Player player, String name) {
        if (SyncListener.playerPotions.containsKey(player.getUniqueId())) {
            for (VexPotion potion : SyncListener.playerPotions.get(player.getUniqueId())) {
                if (!potion.name.equals(name)) continue;
                return potion;
            }
        }
        return null;
    }

    @NotNull
    public static List<VexPotion> getPlayerActiveVexPotions(Player player) {
        if (SyncListener.playerPotions.containsKey(player.getUniqueId())) {
            return SyncListener.playerPotions.get(player.getUniqueId());
        }
        return new CopyOnWriteArrayList<>();
    }

    @Deprecated
    public static void sendFlowView(Player player, String content, int time) {
        String data = "<FlowView><#>" + time + "<#>" + PlaceholderUtil.replacePlaceholders(content, player) + "<#>true";
        PacketSender.send(player, new FlowViewPacket(data));
    }

    public static void sendFlowView(Player player, String content, int time, boolean keepOpen) {
        String data = "<FlowView><#>" + time + "<#>" + PlaceholderUtil.replacePlaceholders(content, player) + "<#>" + keepOpen;
        PacketSender.send(player, new FlowViewPacket(data));
    }

    public static void registerScoreBoardGroup(VexScoreBoard board) {
        ScoreboardManager.scoreboards.put(board.name, board);
    }

    public static void setWorldScoreBoard(String world, String board) {
        ScoreboardManager.worldOverrides.put(world, board);
    }

    public static void setDefaultScoreBoard(String board) {
        ScoreboardManager.worldOverrides.remove(board);
    }

    public static void addChatChannel(VexChatChannel channel) {
        ChatManager.registerChannel(channel);
    }
    public static void sendAnnounceMessage(Player player, String text, AnnounceType type) {
        PacketSender.send(player, new AnnouncePacket(text, type));
    }

    public static int getPlayerClientWindowWidth(Player player) {
        return GuiOpenListener.clientWidths.getOrDefault(player.getName(), 0);
    }

    public static int getPlayerClientWindowHeight(Player player) {
        return GuiOpenListener.clientHeights.getOrDefault(player.getName(), 0);
    }

    public static void registerInventoryExtra(String name, Supplier<? extends VexInventoryExtra> supplier) {
        InventoryManager.registerExtra(name, supplier);
    }
}

package lk.vexview;

import java.io.File;
import java.util.List;
import lk.vexview.api.VexViewAPI;
import lk.vexview.command.CommandManager;
import lk.vexview.compat.Features;
import lk.vexview.config.ButtonLoader;
import lk.vexview.config.GifImageLoader;
import lk.vexview.config.GuiLoader;
import lk.vexview.config.ImageLoader;
import lk.vexview.config.ResourceIndex;
import lk.vexview.config.SlotLoader;
import lk.vexview.config.TextLoader;
import lk.vexview.inventory.PageInventoryExtra;
import lk.vexview.lang.Lang;
import lk.vexview.listener.GuiOpenListener;
import lk.vexview.listener.SyncListener;
import lk.vexview.listener.VerificationListener;
import lk.vexview.manager.GameMenuManager;
import lk.vexview.manager.InventoryManager;
import lk.vexview.manager.PlaceholderUtil;
import lk.vexview.manager.ScoreboardContentManager;
import lk.vexview.manager.ScoreboardManager;
import lk.vexview.manager.TagLoader;
import lk.vexview.network.PacketSender;
import lk.vexview.storage.Database;
import lk.vexview.storage.PotionStore;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin implements TabCompleter {
    public static Main main;
    public static String path;
    public static boolean AuthmeHook;

    @Override
    public void onLoad() {
        main = this;
        path = this.getDataFolder().toString();
        PacketSender.initChannels();
        Lang.load();
        super.onLoad();
    }

    @Override
    public void onEnable() {
        Bukkit.getConsoleSender().sendMessage("§a======== §6VexView-Remake > " + Lang.LOAD_START + " §a========");
        Bukkit.getConsoleSender().sendMessage("§a>§b " + Lang.USE_VEXVIEW);
        Bukkit.getConsoleSender().sendMessage("§a> " + Lang.LANG_SET);
        try {
            if (!new File(path, "vexview.yml").exists()) {
                main.saveResource("vexview.yml", false);
            }
            PacketSender.enable(this);
            ButtonLoader.init();
            GifImageLoader.init();
            VerificationListener.init();
            GuiLoader.init();
            ImageLoader.init();
            TextLoader.init();
            SlotLoader.init();
            GameMenuManager.init();
            TagLoader.init();
            Features.init();
            InventoryManager.init();
            VexViewAPI.registerInventoryExtra("page", PageInventoryExtra::new);
            InventoryManager.startRefresh();
            Bukkit.getPluginManager().registerEvents(new GuiOpenListener(), main);
            Bukkit.getPluginManager().registerEvents(new VerificationListener(), main);
            Bukkit.getPluginManager().registerEvents(new SyncListener(), main);
            Bukkit.getPluginManager().registerEvents(new Features(), main);
            String version = Bukkit.getVersion();
            Bukkit.getConsoleSender().sendMessage("§a> " + Lang.YOUR_VERSION + " §f" + version);
        } catch (Exception exception) {
            exception.printStackTrace();
            Bukkit.getConsoleSender().sendMessage("§a======== §6VexView-Remake > " + Lang.CANT_LOAD_VEXVIEW + " §a========");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        ResourceIndex.loadGuiFiles();
        ResourceIndex.loadImageFiles();
        ResourceIndex.loadTextFiles();
        ResourceIndex.loadButtonFiles();
        ResourceIndex.loadTagFiles();
        if (Database.connect()) {
            Bukkit.getConsoleSender().sendMessage("§a> " + Lang.DATABASE_LOAD);
        } else {
            Bukkit.getConsoleSender().sendMessage("§7> " + Lang.DATABASE_NONE);
        }
        PotionStore.startTicker();
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            Bukkit.getConsoleSender().sendMessage("§a> PlaceholderAPI " + Lang.LOAD_HOOK_SUCCESS);
            PlaceholderUtil.enabled = true;
        } else {
            Bukkit.getConsoleSender().sendMessage("§a> §7PlaceholderAPI " + Lang.LOAD_HOOK_SKIP);
        }
        ScoreboardManager.load();
        if (ScoreboardManager.config.getBoolean("scoreboard", false)) {
            ScoreboardContentManager.init();
            ScoreboardManager.startRefresh();
        }
        Bukkit.getConsoleSender().sendMessage("§a> §f" + Lang.LOAD_FINISH);
        Bukkit.getConsoleSender().sendMessage("§a> " + Lang.LOAD_INFO_AUTHOR + " §f" + String.join(", ", getDescription().getAuthors()) + " §a| " + Lang.LOAD_INFO_VERSION);
        Bukkit.getConsoleSender().sendMessage("§a======== §6VexView-Remake > " + Lang.LOAD_END + " §a========");
    }

    @Override
    public void onDisable() {
        ScoreboardManager.cancelRefresh();
        InventoryManager.cancelRefresh();
        Features.shutdown();
        PacketSender.disable();
        VexViewAPI.shutdown();
        Database.close();
        AuthmeHook = false;
        if (main == this) {
            main = null;
        }
        super.onDisable();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            if (player.hasPermission("vexview.admin") || player.isOp()) {
                CommandManager.execute(player, command, label, args);
            } else {
                player.sendMessage("§c" + Lang.COMMAND_NO_PERMISSION);
            }
        } else {
            CommandManager.execute(sender, command, label, args);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return CommandManager.tabComplete(sender, command, label, args);
    }
}

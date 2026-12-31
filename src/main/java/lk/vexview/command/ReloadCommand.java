package lk.vexview.command;

import lk.vexview.config.ButtonLoader;
import lk.vexview.config.GifImageLoader;
import lk.vexview.config.GuiLoader;
import lk.vexview.config.ImageLoader;
import lk.vexview.config.ResourceIndex;
import lk.vexview.config.SlotLoader;
import lk.vexview.config.TextLoader;
import lk.vexview.compat.Features;
import lk.vexview.lang.Lang;
import lk.vexview.listener.VerificationListener;
import lk.vexview.manager.GameMenuManager;
import lk.vexview.manager.InventoryManager;
import lk.vexview.manager.ScoreboardContentManager;
import lk.vexview.manager.ScoreboardManager;
import lk.vexview.manager.TagLoader;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class ReloadCommand {
    protected ReloadCommand() {
    }

    public static void reload(Player player, boolean notifyPlayer) {
        ScoreboardManager.cancelRefresh();
        InventoryManager.cancelRefresh();
        ButtonLoader.init();
        GifImageLoader.init();
        GuiLoader.init();
        ImageLoader.init();
        TextLoader.init();
        SlotLoader.init();
        GameMenuManager.init();
        VerificationListener.refreshMenus();
        TagLoader.init();
        Features.init();
        InventoryManager.init();
        VerificationListener.init();
        ResourceIndex.loadGuiFiles();
        ResourceIndex.loadImageFiles();
        ResourceIndex.loadTextFiles();
        ResourceIndex.loadButtonFiles();
        ResourceIndex.loadTagFiles();
        ScoreboardManager.load();
        if (ScoreboardManager.config.getBoolean("scoreboard", false)) {
            ScoreboardContentManager.init();
            ScoreboardManager.startRefresh();
        }
        InventoryManager.startRefresh();
        if (notifyPlayer && player != null) {
            player.sendMessage("§a" + Lang.COMMAND_RELOAD_SUCCESS);
            return;
        }
        Bukkit.getConsoleSender().sendMessage("§a" + Lang.COMMAND_RELOAD_SUCCESS);
    }
}

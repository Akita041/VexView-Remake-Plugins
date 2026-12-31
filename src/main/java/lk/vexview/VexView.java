package lk.vexview;

import java.io.File;
import lk.vexview.item.ItemSerializer;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class VexView {
    private static VexView instance = null;
    private String version;
    private String user;
    private boolean slotSupport;
    private boolean scrollingListSupport;

    private VexView() {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(new File(Main.path, "vexview.yml"));
        this.user = config.getString("user");
        this.version = Main.main.getDescription().getVersion();
        this.scrollingListSupport = Bukkit.getBukkitVersion().contains("1.7");
        this.slotSupport = ItemSerializer.enabled;
    }

    public String getVersion() {
        return this.version;
    }

    @Deprecated
    public String getUser() {
        return this.user;
    }

    public boolean isSlotSupport() {
        return this.slotSupport;
    }

    public boolean isScrollingListSupport() {
        return this.scrollingListSupport;
    }

    @Deprecated
    public int getPlayerClientWindowWidth(Player player) {
        return GuiOpenListener.clientWidths.getOrDefault(player.getName(), 0);
    }

    @Deprecated
    public int getPlayerClientWindowHeight(Player player) {
        return GuiOpenListener.clientHeights.getOrDefault(player.getName(), 0);
    }

    public static VexView getInstance() {
        if (instance == null) {
            instance = new VexView();
        }
        return instance;
    }
}

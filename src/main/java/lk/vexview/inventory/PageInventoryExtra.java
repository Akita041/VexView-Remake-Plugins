package lk.vexview.inventory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import lk.vexview.Main;
import lk.vexview.config.ButtonLoader;
import lk.vexview.config.ImageLoader;
import lk.vexview.config.TextLoader;
import lk.vexview.gui.components.ExtraComponent;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexImage;
import lk.vexview.gui.components.VexText;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

/**
 * The built-in "page" inventory extra, rendering paginated content.
 */
public final class PageInventoryExtra extends VexInventoryExtra {
    private static final Map<UUID, Integer> currentPage = new ConcurrentHashMap<>();
    private static final List<Page> pages = new CopyOnWriteArrayList<>();

    public PageInventoryExtra() {
        super("page");
    }

    public static void init() {
        pages.clear();
        File dir = new File(Main.path + "/inventory/pages");
        if (!dir.exists()) {
            Main.main.saveResource("inventory/pages/example.yml", true);
        }
        File[] files = dir.listFiles(file -> file.isFile() && file.getName().endsWith(".yml"));
        if (files == null) {
            Main.main.getLogger().warning("无法读取背包分页目录 " + dir);
            return;
        }
        java.util.Arrays.sort(files, java.util.Comparator.comparing(File::getName));
        for (File file : files) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            Page page = new Page(
                    ButtonLoader.loadButtons(config.getStringList("button")),
                    TextLoader.loadTexts(config.getStringList("text")),
                    ImageLoader.loadImages(config.getStringList("image")));
            String background = config.getString("back", "");
            if (!background.isBlank()) {
                page.background = new VexImage("back", 0, 0, 100, 166);
                page.background.setUrl(background);
            }
            pages.add(page);
        }
    }

    public static int getPage(Player player) {
        if (player == null) {
            return 0;
        }
        return Math.max(0, currentPage.getOrDefault(player.getUniqueId(), 0));
    }

    @Override
    public void init(Player player) {
        this.clearComponents();
        if (!currentPage.containsKey(player.getUniqueId()) || currentPage.get(player.getUniqueId()) >= pages.size()) {
            currentPage.put(player.getUniqueId(), 0);
        }
        VexComponents switchButton = new VexButton("switch", -50, 61, 19, 18);
        ((lk.vexview.core.component.button.VexButton) switchButton).setText("");
        ((lk.vexview.core.component.button.VexButton) switchButton).setImageUrl("[local]sidebar.png");
        ((VexButton) switchButton).setFunction(button -> this.onSwitch(player));
        this.addComponent((ExtraComponent) switchButton);
        if (currentPage.get(player.getUniqueId()) != -1 && !pages.isEmpty()) {
            Page current = pages.get(currentPage.get(player.getUniqueId()));
            if (current.background != null) {
                this.addComponent(current.background);
            }
            VexComponents pageImg = new VexImage("pageimg", 100, 3, 13, 13);
            ((VexImage) pageImg).setUrl("[local]backpack_button.png");
            this.addComponent((ExtraComponent) pageImg);
            VexComponents pageTxt = new VexText("pagetxt", 104, 5, 20, 10);
            ((VexText) pageTxt).setContent("" + (currentPage.get(player.getUniqueId()) + 1));
            this.addComponent((ExtraComponent) pageTxt);
            VexComponents next = new VexButton("page1", 100, 132, 16, 16);
            ((lk.vexview.core.component.button.VexButton) next).setText(">");
            ((lk.vexview.core.component.button.VexButton) next).setImageUrl("[local]page.png");
            ((VexButton) next).setFunction(button -> this.nextPage(player));
            this.addComponent((ExtraComponent) next);
            VexComponents prev = new VexButton("page2", 100, 150, 16, 16);
            ((lk.vexview.core.component.button.VexButton) prev).setText("<");
            ((lk.vexview.core.component.button.VexButton) prev).setImageUrl("[local]page.png");
            ((VexButton) prev).setFunction(button -> this.prevPage(player));
            this.addComponent((ExtraComponent) prev);
            current.components.forEach(this::addComponent);
        }
    }

    private void prevPage(Player player) {
        Bukkit.getScheduler().runTask(Main.main, () -> {
            int page = currentPage.getOrDefault(player.getUniqueId(), 0);
            if (page > 0) {
                currentPage.put(player.getUniqueId(), page - 1);
                this.refursh(player);
            }
        });
    }

    private void nextPage(Player player) {
        Bukkit.getScheduler().runTask(Main.main, () -> {
            int page = currentPage.getOrDefault(player.getUniqueId(), 0);
            if (page + 1 < pages.size()) {
                currentPage.put(player.getUniqueId(), page + 1);
                this.refursh(player);
            }
        });
    }

    private void onSwitch(Player player) {
        Bukkit.getScheduler().runTask(Main.main, () -> {
            currentPage.compute(player.getUniqueId(), (id, page) -> page != null && page == -1 ? 0 : -1);
            this.refursh(player);
        });
    }

    private static final class Page {
        public List<ExtraComponent> components = new ArrayList<>();
        public VexImage background;

        public Page(List<VexButton> buttons, List<VexText> texts, List<VexImage> images) {
            buttons.forEach(this.components::add);
            texts.forEach(this.components::add);
            images.forEach(this.components::add);
        }
    }
}

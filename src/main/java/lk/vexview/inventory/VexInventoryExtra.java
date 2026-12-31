package lk.vexview.inventory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lk.vexview.manager.InventoryManager;
import lk.vexview.gui.components.ButtonFunction;
import lk.vexview.gui.components.ExtraComponent;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexSlot;
import org.bukkit.entity.Player;

public abstract class VexInventoryExtra {
    private String name;
    private List<ExtraComponent> components = new CopyOnWriteArrayList<ExtraComponent>();

    public VexInventoryExtra(String name) {
        this.name = name;
    }

    public abstract void init(Player player);

    public void addComponent(ExtraComponent extraComponent) {
        this.components.add(extraComponent);
    }

    public List<ExtraComponent> getComponents() {
        return this.components;
    }

    public void clearComponents() {
        this.components.clear();
    }

    public String getName() {
        return this.name;
    }

    public void onButtonClick(Player player, VexButton vexButton) {
        ButtonFunction buttonFunction = vexButton.getButtonFunction();
        if (buttonFunction != null) {
            buttonFunction.execute(player);
        }
    }

    public void onSlotClick(Player player, VexSlot vexSlot) {
    }

    public void onGuiOpened(Player player) {
    }

    public void onGuiClosed(Player player) {
    }

    protected final void refursh(Player player) {
        InventoryManager.send(player);
    }
}

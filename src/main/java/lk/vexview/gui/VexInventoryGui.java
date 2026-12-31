package lk.vexview.gui;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.misc.VexList;
import lk.vexview.gui.components.ScrollingListComponent;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexScrollingList;
import lk.vexview.gui.components.VexSlot;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class VexInventoryGui extends VexGui {
    public int slotLeft = 0;
    public int slotTop = 0;
    private ItemStack crossItem = null;

    public VexInventoryGui(String url, int x, int y, int width, int height, int displayWidth, int displayHeight, int slotLeft, int slotTop) {
        super(url, x, y, width, height, displayWidth, displayHeight);
        this.slotLeft = slotLeft;
        this.slotTop = slotTop;
    }

    public static ItemStack[] getInventoryItems(Player player) {
        return player.getInventory().getContents();
    }

    public void setCrossItem(ItemStack itemStack) {
        this.crossItem = itemStack;
    }

    public ItemStack getCrossItem() {
        return this.crossItem;
    }

    @Override
    public VexInventoryGui clone() {
        VexInventoryGui copy = (VexInventoryGui) super.clone();
        copy.crossItem = null;
        copy.components.replaceAll(VexInventoryGui::copyComponent);
        return copy;
    }

    private static VexComponents copyComponent(VexComponents component) {
        if (component instanceof VexSlot slot) {
            VexSlot copy = slot.clone();
            copy.setItem(null);
            return copy;
        }
        if (component instanceof VexScrollingList scrollingList) {
            VexScrollingList copy = scrollingList.clone();
            copy.list.replaceAll(child -> child instanceof VexComponents nested
                    ? (ScrollingListComponent) copyComponent(nested) : child);
            return copy;
        }
        if (component instanceof VexList list) {
            VexList copy = new VexList(list.getId(), list.getX(), list.getY(), list.getWidth(), list.getHeight());
            copy.setContentHeight(list.getContentHeight());
            copy.setScrollOffset(list.getScrollOffset());
            copy.setChildren(copyChildren(list.getChildren()));
            return copy;
        }
        if (component instanceof lk.vexview.core.component.VexScrollingList list) {
            var copy = new lk.vexview.core.component.VexScrollingList(
                    list.getId(), list.getX(), list.getY(), list.getWidth(), list.getHeight());
            copy.setItems(list.getItems() == null ? null : new ArrayList<>(list.getItems()));
            copy.setScrollPosition(list.getScrollPosition());
            copy.setVisibleItemCount(list.getVisibleItemCount());
            copy.setItemHeight(list.getItemHeight());
            copy.setItemColor(list.getItemColor());
            copy.setNestedComponents(copyChildren(list.getNestedComponents()));
            return copy;
        }
        return component;
    }

    private static List<VexComponent> copyChildren(List<VexComponent> children) {
        List<VexComponent> copies = new ArrayList<>();
        if (children != null) {
            for (VexComponent child : children) {
                copies.add(child instanceof VexComponents nested ? copyComponent(nested) : child);
            }
        }
        return copies;
    }
}

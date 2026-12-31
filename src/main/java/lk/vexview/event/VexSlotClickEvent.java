package lk.vexview.event;

import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexEventCallable;
import lk.vexview.gui.components.VexSlot;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class VexSlotClickEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private ClickType clickType;
    private Player player;
    private ItemStack item;
    private int slotId = -1;

    public VexSlotClickEvent(ClickType clickType, Player player, int slotId) {
        this.clickType = clickType;
        this.player = player;
        VexGui gui = GuiOpenListener.openGuis.get(player);
        if (gui != null) {
            handleSlot(gui, gui.getSlotById(slotId));
        }
    }

    public VexSlotClickEvent(ClickType clickType, Player player, String slotId) {
        this.clickType = clickType;
        this.player = player;
        VexGui gui = GuiOpenListener.openGuis.get(player);
        if (gui != null) {
            handleSlot(gui, gui.getSlotById(slotId));
        }
    }

    private void handleSlot(VexGui gui, VexSlot slot) {
        if (slot == null) return;
        this.item = slot.getItem();
        this.slotId = slot.getID();
        if (gui instanceof VexEventCallable callable) {
            callable.onSlotClick(player, slot, clickType);
        }
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Player getPlayer() {
        return this.player;
    }

    public ClickType getClickType() {
        return this.clickType;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public int getID() {
        return this.slotId;
    }

    public static enum ClickType {
        RIGHT_CLICK,
        LEFT_CLICK,
        MIDDLE_CLICK;

    }
}

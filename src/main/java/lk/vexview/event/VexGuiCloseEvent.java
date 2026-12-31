package lk.vexview.event;

import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexEventCallable;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class VexGuiCloseEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private VexGui gui;

    public VexGuiCloseEvent(Player player) {
        this.player = player;
        this.gui = GuiOpenListener.openGuis.get(player);
        if (GuiOpenListener.pendingGuis.get(player) != null && GuiOpenListener.pendingGuis.get(player).equals(GuiOpenListener.openGuis.get(player))) {
            GuiOpenListener.pendingGuis.remove(player);
            GuiOpenListener.openGuis.remove(player);
        }
        if (this.gui instanceof VexEventCallable callable) {
            callable.onGuiClosed(player);
        }
    }

    public Player getPlayer() {
        return this.player;
    }

    public VexGui getGui() {
        return this.gui;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}


package lk.vexview.event;

import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexEventCallable;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class VexGuiOpenEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private VexGui gui;

    public VexGuiOpenEvent(Player player) {
        this.player = player;
        if (GuiOpenListener.pendingGuis.containsKey(player)) {
            GuiOpenListener.openGuis.put(player, GuiOpenListener.pendingGuis.get(player));
        }
        this.gui = GuiOpenListener.openGuis.get(player);
        if (this.gui instanceof VexEventCallable callable) {
            callable.onGuiOpened(player);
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

    public VexGui getGui() {
        return this.gui;
    }
}


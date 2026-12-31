package lk.vexview.event;

import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexEventCallable;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ButtonClickEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private VexButton button;
    private VexGui gui;
    private boolean cancelled = false;

    public ButtonClickEvent(VexButton vexButton, VexGui vexGui, Player player) {
        this.player = player;
        this.gui = vexGui;
        this.button = vexButton;
        if (GuiOpenListener.openGuis.containsKey(player)) {
            VexGui openGui = GuiOpenListener.openGuis.get(player);
            if (openGui instanceof VexEventCallable) {
                ((VexEventCallable)openGui).onButtonClick(player, this.button);
            }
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

    public VexButton getButton() {
        return this.button;
    }

    public VexGui getGui() {
        return this.gui;
    }

    public Object getButtonID() {
        return this.button.getId();
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}

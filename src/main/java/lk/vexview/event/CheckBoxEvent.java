package lk.vexview.event;

import lk.vexview.gui.components.VexCheckBox;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class CheckBoxEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private VexCheckBox checkBox;

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public CheckBoxEvent(Player player, VexCheckBox vexCheckBox) {
        this.player = player;
        this.checkBox = vexCheckBox;
    }

    public Player getPlayer() {
        return this.player;
    }

    public VexCheckBox getCheckBox() {
        return this.checkBox;
    }
}


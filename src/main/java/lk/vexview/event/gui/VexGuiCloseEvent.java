package lk.vexview.event.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

@Deprecated
public class VexGuiCloseEvent extends lk.vexview.event.VexGuiCloseEvent {
    public VexGuiCloseEvent(Player player) {
        super(player);
    }

    public static HandlerList getHandlerList() {
        return lk.vexview.event.VexGuiCloseEvent.getHandlerList();
    }
}


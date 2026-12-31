package lk.vexview.event.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

@Deprecated
public class VexGuiOpenEvent extends lk.vexview.event.VexGuiOpenEvent {
    public VexGuiOpenEvent(Player player) {
        super(player);
    }

    public static HandlerList getHandlerList() {
        return lk.vexview.event.VexGuiOpenEvent.getHandlerList();
    }
}


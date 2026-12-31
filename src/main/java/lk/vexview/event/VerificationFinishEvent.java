package lk.vexview.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class VerificationFinishEvent extends Event {
    private Player player;
    private static final HandlerList HANDLERS = new HandlerList();

    public VerificationFinishEvent(Player player) {
        this.player = player;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public Player getPlayer() {
        return this.player;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}


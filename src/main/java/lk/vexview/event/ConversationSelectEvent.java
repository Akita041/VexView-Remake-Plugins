package lk.vexview.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ConversationSelectEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private int option;
    private Player player;

    public ConversationSelectEvent(int option, Player player) {
        this.option = option;
        this.player = player;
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

    public int getOption() {
        return this.option;
    }
}


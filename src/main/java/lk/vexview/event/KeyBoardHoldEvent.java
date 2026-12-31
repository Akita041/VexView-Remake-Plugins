package lk.vexview.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class KeyBoardHoldEvent extends Event {
    private int key;
    private Player player;
    private KeyBoardPressEvent.KeyPressType keyPressType;
    private static final HandlerList HANDLERS = new HandlerList();

    public KeyBoardHoldEvent(int key, Player player, String context) {
        this.key = key;
        this.player = player;
        this.keyPressType = KeyBoardPressEvent.KeyPressType.valueOf(context);
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public int getKey() {
        return this.key;
    }

    public Player getPlayer() {
        return this.player;
    }

    public KeyBoardPressEvent.KeyPressType getType() {
        return this.keyPressType;
    }
}


package lk.vexview.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerClientWindowSizeEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private int windowWidth;
    private int windowHeight;

    public PlayerClientWindowSizeEvent(Player player, int windowWidth, int windowHeight) {
        this.player = player;
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public int getClientWindowWidth() {
        return this.windowWidth;
    }

    public int getClientWindowHeight() {
        return this.windowHeight;
    }

    public Player getPlayer() {
        return this.player;
    }
}


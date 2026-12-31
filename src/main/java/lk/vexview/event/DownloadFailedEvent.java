package lk.vexview.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class DownloadFailedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private Type type = null;

    public DownloadFailedEvent(Player player, Type type) {
        this.player = player;
        this.type = type;
    }

    public Player getPlayer() {
        return this.player;
    }

    public Type getType() {
        return this.type;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public static enum Type {
        GUI,
        IMAGE,
        BUTTON,
        LOGIN_IMAGE,
        BQ_NPC_IMAGE,
        SCOREBOARD_IMAGE,
        HUD,
        CHECKBOX,
        GIFIMAGE;

    }
}


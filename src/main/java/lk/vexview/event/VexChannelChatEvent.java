package lk.vexview.event;

import lk.vexview.chat.VexChatChannel;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class VexChannelChatEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final VexChatChannel channel;
    private final String message;
    private boolean cancelled;

    public VexChannelChatEvent(VexChatChannel vexChatChannel, Player player, String message) {
        this.channel = vexChatChannel;
        this.player = player;
        this.message = message;
    }

    public Player getPlayer() {
        return this.player;
    }

    public VexChatChannel getChannel() {
        return this.channel;
    }

    public String getMessage() {
        return this.message;
    }

    public String getChatMessage() {
        return this.message;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}


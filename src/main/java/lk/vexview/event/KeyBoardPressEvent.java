package lk.vexview.event;

import lk.vexview.gui.components.VexEventCallable;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class KeyBoardPressEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private int key;
    private Player player;
    private boolean pressed;
    private KeyPressType keyPressType;

    public KeyBoardPressEvent(int key, Player player, boolean pressed, String context) {
        this.key = key;
        this.player = player;
        this.pressed = pressed;
        try {
            this.keyPressType = KeyPressType.valueOf((String)context);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            this.keyPressType = KeyPressType.GUI;
        }
        if (this.keyPressType == KeyPressType.GUI && GuiOpenListener.openGuis.containsKey(player)) {
            Object openGui = GuiOpenListener.openGuis.get(player);
            if (openGui instanceof VexEventCallable) {
                ((VexEventCallable)openGui).onKeyPressed(player, key, pressed);
            }
        }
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

    public boolean getEventKeyState() {
        return this.pressed;
    }

    public KeyPressType getType() {
        return this.keyPressType;
    }

    public static enum KeyPressType {
        GUI,
        NOGUI;

    }
}

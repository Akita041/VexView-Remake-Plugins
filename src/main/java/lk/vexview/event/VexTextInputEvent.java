package lk.vexview.event;

import java.util.Objects;
import lk.vexview.gui.components.VexComponents;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public final class VexTextInputEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final VexComponents component;
    private final String value;

    public VexTextInputEvent(Player player, VexComponents vexComponents, String value) {
        this.player = Objects.requireNonNull(player, "player");
        this.component = Objects.requireNonNull(vexComponents, "component");
        this.value = value == null ? "" : value;
    }

    public final Player getPlayer() {
        return this.player;
    }

    public final VexComponents getComponent() {
        return this.component;
    }

    public final String getComponentId() {
        return this.component.getId();
    }

    public final String getValue() {
        return this.value;
    }

    public final HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}


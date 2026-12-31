package lk.vexview.event;

import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexEventCallable;
import lk.vexview.gui.components.VexSlot;
import lk.vexview.listener.GuiOpenListener;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class VexSlotInteractEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private Player player;
    private ItemStack item;
    private int slotId;
    private boolean cancelled = false;

    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public VexSlotInteractEvent(Player player, int slotId) {
        this.player = player;
        VexGui gui = GuiOpenListener.openGuis.get(player);
        if (gui != null) {
            int slotIndex = 0;
            for (VexComponents component : gui.getComponents()) {
                if (!(component instanceof VexSlot slot)) continue;
                if (slotIndex == slotId) {
                    this.item = slot.getItem();
                    slotId = slot.getID();
                    break;
                }
                ++slotIndex;
            }
        }
        this.slotId = slotId;
    }

    public VexSlotInteractEvent(Player player, int slotId, ItemStack itemStack) {
        this.player = player;
        this.slotId = slotId;
        this.item = itemStack == null ? null : itemStack.clone();
    }

    public Player getPlayer() {
        return this.player;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public boolean isInventory() {
        return this.slotId < 0;
    }

    public int getId() {
        if (this.isInventory()) {
            return this.slotId + 36;
        }
        return this.slotId;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public static class Post extends VexSlotInteractEvent {
        public Post(Player player, int slotId) {
            super(player, slotId);
            if (GuiOpenListener.openGuis.get(player) instanceof VexEventCallable callable) {
                callable.onSlotInteractPost(player, slotId, this.isInventory());
            }
        }

        public Post(Player player, int slotId, ItemStack itemStack) {
            super(player, slotId, itemStack);
            if (GuiOpenListener.openGuis.get(player) instanceof VexEventCallable callable) {
                callable.onSlotInteractPost(player, this.getId(), this.isInventory());
            }
        }
    }

    public static class Pre extends VexSlotInteractEvent {
        private boolean interactionCancelled = false;

        public Pre(Player player, int slotId) {
            super(player, slotId);
            if (GuiOpenListener.openGuis.get(player) instanceof VexEventCallable callable) {
                callable.onSlotInteractPre(player, slotId, this.isInventory());
            }
        }

        public Pre(Player player, int slotId, ItemStack itemStack) {
            super(player, slotId, itemStack);
            if (GuiOpenListener.openGuis.get(player) instanceof VexEventCallable callable) {
                callable.onSlotInteractPre(player, this.getId(), this.isInventory());
            }
        }

        @Override
        public boolean isCancelled() {
            return this.interactionCancelled;
        }

        @Override
        public void setCancelled(boolean cancelled) {
            this.interactionCancelled = cancelled;
        }
    }
}

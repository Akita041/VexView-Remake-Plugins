package lk.vexview.gui.components;

import lk.vexview.event.VexSlotClickEvent;
import org.bukkit.entity.Player;

public interface VexEventCallable {
    public void onKeyPressed(Player player, int key, boolean pressed);

    public void onSlotClick(Player player, VexSlot slot, VexSlotClickEvent.ClickType clickType);

    public void onSlotInteractPre(Player player, int slotId, boolean inventorySlot);

    public void onSlotInteractPost(Player player, int slotId, boolean inventorySlot);

    public void onButtonClick(Player player, VexButton button);

    public void onGuiOpened(Player player);

    public void onGuiClosed(Player player);
}


package lk.vexview.gui.components;

import lk.vexview.core.protocol.v3.dto.inventory.ItemData;
import lk.vexview.item.ItemSerializer;
import org.bukkit.inventory.ItemStack;

public class VexSlot extends lk.vexview.core.component.VexSlot implements Cloneable, DynamicComponent, ExtraComponent, ScrollingListComponent {
    private ItemStack item;
    public String typedtext;

    public VexSlot() {
        this.initializeSlot();
    }

    public VexSlot(int slotId, int x, int y, ItemStack itemStack) {
        super(String.valueOf(slotId), x, y, 18, 18);
        this.initializeSlot();
        this.setSlotIndex(slotId);
        this.setItem(itemStack);
    }

    public VexSlot(int x, int y, int width, int height, ItemStack itemStack) {
        super("slot", x, y, width, height);
        this.initializeSlot();
        this.setItem(itemStack);
    }

    public ItemStack getItem() {
        return this.item;
    }

    public void setItem(ItemStack itemStack) {
        ItemData itemData = itemStack == null || itemStack.getType().isAir() ? null : ItemSerializer.serialize(itemStack);
        this.item = itemStack;
        this.setItemData(itemData);
    }

    @Override
    public int getID() {
        return this.getSlotIndex();
    }

    public void setId(int id) {
        this.setSlotIndex(id);
        super.setId(String.valueOf(id));
    }

    private void initializeSlot() {
        this.setDragIn(true);
        this.setDragOut(true);
        this.setTakeBackOnClose(true);
    }

    public VexSlot clone() {
        try {
            VexSlot vexSlot = (VexSlot)super.clone();
            vexSlot.setItem(this.item == null ? null : this.item.clone());
            return vexSlot;
        } catch (CloneNotSupportedException cloneNotSupportedException) {
            throw new AssertionError(cloneNotSupportedException);
        }
    }
}

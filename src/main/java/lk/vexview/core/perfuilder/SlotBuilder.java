package lk.vexview.core.perfuilder;

import lk.vexview.core.component.VexSlot;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;

public class SlotBuilder {
    private final VexSlot component;

    public SlotBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexSlot(id, x, y, width, height);
    }

    public SlotBuilder index(int index) {
        this.component.setSlotIndex(index);
        return this;
    }

    public SlotBuilder dragIn(boolean dragIn) {
        this.component.setDragIn(dragIn);
        return this;
    }

    public SlotBuilder dragOut(boolean dragOut) {
        this.component.setDragOut(dragOut);
        return this;
    }

    public SlotBuilder takeBackOnClose(boolean takeBackOnClose) {
        this.component.setTakeBackOnClose(takeBackOnClose);
        return this;
    }

    public SlotBuilder itemId(String itemId) {
        this.component.setItemId(itemId);
        return this;
    }

    public SlotBuilder item(ItemData itemData) {
        this.component.setItemData(itemData);
        return this;
    }

    public VexSlot build() {
        return this.component;
    }
}


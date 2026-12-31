package lk.vexview.builders;

import lk.vexview.gui.components.VexSlot;
import org.bukkit.inventory.ItemStack;

public class SlotBuilder extends Locator {
    protected int id;
    protected ItemStack item;

    protected SlotBuilder() {
    }

    public static SlotBuilder builder() {
        return new SlotBuilder();
    }

    @Override
    public SlotBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    @Override
    public SlotBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    public SlotBuilder item(ItemStack itemStack) {
        this.item = itemStack;
        return this;
    }

    public SlotBuilder id(int id) {
        this.id = id;
        return this;
    }

    public VexSlot build() {
        return new VexSlot(this.id, this.xOffset, this.yOffset, this.item);
    }

    @Override
    public SlotBuilder copy(Locator locator) {
        SlotBuilder slotBuilder = new SlotBuilder();
        this.copyLocationTo(slotBuilder, locator);
        slotBuilder.id = this.id;
        slotBuilder.item = this.item;
        return slotBuilder;
    }
}


package lk.vexview.core.component;

import lk.vexview.core.protocol.v3.dto.inventory.ItemData;
import lk.vexview.gui.components.VexComponents;

public class VexSlot extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private int slotIndex = -1;
    private boolean dragIn;
    private boolean dragOut;
    private String itemId;
    private byte[] itemBytes;
    private ItemData itemData;
    private boolean takeBackOnClose;

    public VexSlot() {
    }

    public VexSlot(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public int getY() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public String getType() {
        return this.getTypeTag();
    }

    @Override
    public String getTypeTag() {
        return "slot";
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getSlotIndex() {
        return this.slotIndex;
    }

    public void setSlotIndex(int slotIndex) {
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slot index must be non-negative");
        }
        this.slotIndex = slotIndex;
    }

    public boolean isDragIn() {
        return this.dragIn;
    }

    public void setDragIn(boolean dragIn) {
        this.dragIn = dragIn;
    }

    public boolean isDragOut() {
        return this.dragOut;
    }

    public void setDragOut(boolean dragOut) {
        this.dragOut = dragOut;
    }

    public String getItemId() {
        return this.itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
        this.itemBytes = null;
        this.itemData = null;
    }

    public byte[] getItemBytes() {
        if (this.itemBytes == null) {
            return null;
        }
        return (byte[])this.itemBytes.clone();
    }

    public void setItemBytes(byte[] itemBytes) {
        this.itemBytes = itemBytes == null ? null : (byte[])itemBytes.clone();
        this.itemData = null;
    }

    public ItemData getItemData() {
        return this.itemData;
    }

    public void setItemData(ItemData itemData) {
        this.itemData = itemData;
        this.itemId = itemData == null ? null : itemData.itemId();
        this.itemBytes = null;
    }

    public boolean isTakeBackOnClose() {
        return this.takeBackOnClose;
    }

    public void setTakeBackOnClose(boolean takeBackOnClose) {
        this.takeBackOnClose = takeBackOnClose;
    }

    @Deprecated
    public int getID() {
        return this.slotIndex;
    }

    @Deprecated
    public Object getItem() {
        return null;
    }
}


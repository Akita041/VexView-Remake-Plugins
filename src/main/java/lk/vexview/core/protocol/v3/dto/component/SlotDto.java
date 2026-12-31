package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import lk.vexview.core.component.VexSlot;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;

public final class SlotDto implements ComponentDto {
    private final String id;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final int slotIndex;
    private final boolean dragIn;
    private final boolean dragOut;
    private final String itemId;
    private final byte[] itemBytes;
    private final boolean takeBackOnClose;
    private final ItemData itemData;

    public SlotDto(String id, int x, int y, int width, int height, int slotIndex, boolean dragIn, boolean dragOut,
                   String itemId, byte[] itemBytes, boolean takeBackOnClose, ItemData itemData) {
        this.id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "slot");
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slot index must be non-negative");
        }
        if (itemData != null) {
            itemId = itemData.itemId();
            itemBytes = new byte[0];
        }
        itemId = DtoSupport.nullToEmpty(itemId);
        itemBytes = itemBytes == null ? new byte[0] : itemBytes.clone();
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.slotIndex = slotIndex;
        this.dragIn = dragIn;
        this.dragOut = dragOut;
        this.itemId = itemId;
        this.itemBytes = itemBytes;
        this.takeBackOnClose = takeBackOnClose;
        this.itemData = itemData;
    }

    @Override
    public String kind() {
        return "slot";
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("slotIndex", this.slotIndex);
        jsonObject.addProperty("dragIn", this.dragIn);
        jsonObject.addProperty("dragOut", this.dragOut);
        if (!(this.itemData != null || (this.itemId.isEmpty() && this.itemBytes.length <= 0))) {
            jsonObject.addProperty("itemId", this.itemId);
            jsonObject.addProperty("itemBytes", Base64.getEncoder().encodeToString(this.itemBytes));
        } else {
            jsonObject.add("item", this.itemData == null ? JsonNull.INSTANCE : this.itemData.toJson());
        }
        jsonObject.addProperty("takeBackOnClose", this.takeBackOnClose);
        return jsonObject;
    }

    public static SlotDto from(VexSlot component) {
        Objects.requireNonNull(component, "component");
        return new SlotDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getSlotIndex(), component.isDragIn(), component.isDragOut(),
                component.getItemId(), component.getItemBytes(), component.isTakeBackOnClose(), component.getItemData());
    }

    @Override
    public boolean equals(Object candidate) {
        if (!(candidate instanceof SlotDto other)) {
            return false;
        }
        return this.id.equals(other.id)
                && this.x == other.x
                && this.y == other.y
                && this.width == other.width
                && this.height == other.height
                && this.slotIndex == other.slotIndex
                && this.dragIn == other.dragIn
                && this.dragOut == other.dragOut
                && this.itemId.equals(other.itemId)
                && Arrays.equals(this.itemBytes, other.itemBytes)
                && this.takeBackOnClose == other.takeBackOnClose
                && Objects.equals(this.itemData, other.itemData);
    }

    @Override
    public int hashCode() {
        int hash = Objects.hash(this.id, this.x, this.y, this.width, this.height, this.slotIndex, this.dragIn,
                this.dragOut, this.itemId, this.takeBackOnClose, this.itemData);
        return hash * 31 + Arrays.hashCode(this.itemBytes);
    }

    @Override
    public String toString() {
        return "SlotDto[id=" + this.id + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height="
                + this.height + ", slotIndex=" + this.slotIndex + ", dragIn=" + this.dragIn + ", dragOut=" + this.dragOut
                + ", itemId=" + this.itemId + ", takeBackOnClose=" + this.takeBackOnClose + "]";
    }
}

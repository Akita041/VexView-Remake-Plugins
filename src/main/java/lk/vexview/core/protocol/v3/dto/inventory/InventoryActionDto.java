package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;

public final class InventoryActionDto {
    private final UUID viewInstanceId;
    private final String componentId;
    private final long actionSeq;
    private final String parentComponentId;
    private final int slotIndex;
    private final ClickType clickType;

    private InventoryActionDto(UUID viewInstanceId, String componentId, long actionSeq, String parentComponentId,
                               int slotIndex, ClickType clickType) {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        componentId = ComponentDto.validateId(componentId);
        if (actionSeq <= 0L) {
            throw new IllegalArgumentException("actionSeq must be positive");
        }
        String parent = (parentComponentId == null || parentComponentId.isBlank()) ? null
                : ComponentDto.validateId(parentComponentId);
        if (componentId.equals(parent)) {
            throw new IllegalArgumentException("component cannot parent itself");
        }
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slotIndex must be non-negative");
        }
        clickType = Objects.requireNonNull(clickType, "clickType");
        this.viewInstanceId = viewInstanceId;
        this.componentId = componentId;
        this.actionSeq = actionSeq;
        this.parentComponentId = parent;
        this.slotIndex = slotIndex;
        this.clickType = clickType;
    }

    public static InventoryActionDto fromJson(UUID viewInstanceId, String componentId, long actionSeq, JsonObject value) {
        if (value == null) {
            throw new IllegalArgumentException("inventory action value must be an object");
        }
        for (String key : value.keySet()) {
            if (key.equals("slotIndex") || key.equals("clickType") || key.equals("parentComponentId")) continue;
            throw new IllegalArgumentException("unknown inventory action field: " + key);
        }
        JsonElement slotIndexElement = value.get("slotIndex");
        JsonElement clickTypeElement = value.get("clickType");
        if (!(slotIndexElement != null && slotIndexElement.isJsonPrimitive()
                && slotIndexElement.getAsJsonPrimitive().isNumber()
                && slotIndexElement.getAsString().matches("0|[1-9][0-9]*"))) {
            throw new IllegalArgumentException("slotIndex must be a non-negative integer");
        }
        if (clickTypeElement == null || !clickTypeElement.isJsonPrimitive() || !clickTypeElement.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("clickType must be a string");
        }
        String parentComponentId = null;
        if (value.has("parentComponentId")) {
            JsonElement parentElement = value.get("parentComponentId");
            if (parentElement == null || !parentElement.isJsonPrimitive() || !parentElement.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("parentComponentId must be a string");
            }
            parentComponentId = parentElement.getAsString();
        }
        return new InventoryActionDto(viewInstanceId, componentId, actionSeq, parentComponentId,
                slotIndexElement.getAsInt(), ClickType.fromString(clickTypeElement.getAsString()));
    }

    public int slotIndex() {
        return this.slotIndex;
    }

    public ClickType clickType() {
        return this.clickType;
    }

    public enum ClickType {
        LEFT("left"),
        RIGHT("right"),
        MIDDLE("middle");

        private final String id;

        ClickType(String id) {
            this.id = id;
        }

        public static ClickType fromString(String name) {
            for (ClickType clickType : ClickType.values()) {
                if (!clickType.id.equals(name)) continue;
                return clickType;
            }
            throw new IllegalArgumentException("unsupported clickType: " + name);
        }
    }
}

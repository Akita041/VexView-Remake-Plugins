package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;

public final class GuiUpdateData {
    private static final String[] ITEM_FIELDS = new String[]{"item", "cursor"};
    private final UUID viewInstanceId;
    private final long updateSeq;
    private final String operation;
    private final String componentId;
    private final String parentComponentId;
    private final ComponentDto component;
    private final JsonObject fields;

    private GuiUpdateData(UUID viewInstanceId, long updateSeq, String operation, String componentId,
                          String parentComponentId, ComponentDto component, JsonObject fields) {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        if (updateSeq <= 0L) {
            throw new IllegalArgumentException("updateSeq must be positive");
        }
        Objects.requireNonNull(operation, "operation");
        switch (operation.trim()) {
            case "add", "remove", "patch", "replace" -> {
            }
            default -> throw new IllegalArgumentException("unsupported GUI update operation: " + operation);
        }
        operation = operation.trim();
        componentId = ComponentDto.validateId(componentId);
        String parent = (parentComponentId == null || parentComponentId.isBlank()) ? null
                : ComponentDto.validateId(parentComponentId);
        if (component != null
                && !componentId.equals(ComponentDto.of(component.kind(), component.id(), component.data()).id())) {
            throw new IllegalArgumentException("component id does not match update componentId");
        }
        fields = fields == null ? new JsonObject() : fields.deepCopy();
        for (String itemField : ITEM_FIELDS) {
            JsonElement value = fields.get(itemField);
            if (value == null || value.isJsonNull()) continue;
            ItemData.fromJson(value);
        }
        if (operation.equals("add") || operation.equals("replace")) {
            if (component == null) {
                throw new IllegalArgumentException(operation + " requires component");
            }
        } else {
            if (operation.equals("remove") && component != null) {
                throw new IllegalArgumentException("remove must not contain component");
            }
            if (operation.equals("patch") && component != null) {
                throw new IllegalArgumentException("patch must not contain component");
            }
        }
        if (operation.equals("patch") && fields.isEmpty()) {
            throw new IllegalArgumentException("patch requires at least one field");
        }
        if (componentId.equals(parent)) {
            throw new IllegalArgumentException("component cannot parent itself");
        }
        this.viewInstanceId = viewInstanceId;
        this.updateSeq = updateSeq;
        this.operation = operation;
        this.componentId = componentId;
        this.parentComponentId = parent;
        this.component = component;
        this.fields = fields;
    }

    public static GuiUpdateData add(UUID viewInstanceId, long updateSeq, String componentId, String parentComponentId,
                                    ComponentDto component) {
        return new GuiUpdateData(viewInstanceId, updateSeq, "add", componentId, parentComponentId, component, new JsonObject());
    }

    public static GuiUpdateData remove(UUID viewInstanceId, long updateSeq, String componentId, String parentComponentId) {
        return new GuiUpdateData(viewInstanceId, updateSeq, "remove", componentId, parentComponentId, null, new JsonObject());
    }

    public static GuiUpdateData patch(UUID viewInstanceId, long updateSeq, String componentId, String parentComponentId,
                                      JsonObject fields) {
        return new GuiUpdateData(viewInstanceId, updateSeq, "patch", componentId, parentComponentId, null, fields);
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("viewInstanceId", this.viewInstanceId.toString());
        jsonObject.addProperty("updateSeq", this.updateSeq);
        jsonObject.addProperty("operation", this.operation);
        jsonObject.addProperty("componentId", this.componentId);
        if (this.parentComponentId != null) {
            jsonObject.addProperty("parentComponentId", this.parentComponentId);
        }
        if (this.component != null) {
            JsonObject componentObject = new JsonObject();
            componentObject.addProperty("kind", ComponentDto.validateKind(this.component.kind()));
            componentObject.addProperty("id", ComponentDto.validateId(this.component.id()));
            componentObject.add("data", this.component.data());
            jsonObject.add("component", componentObject);
        }
        jsonObject.add("fields", this.fields.deepCopy());
        return jsonObject;
    }

    public long updateSeq() {
        return this.updateSeq;
    }
}

package lk.vexview.network.session;

import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.Envelope;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

/**
 * A parsed V3 GUI action envelope (button click, input change, slot click).
 */
public final class GuiAction {
    private final UUID viewInstanceId;
    private final String componentId;
    private final long actionSeq;
    private final JsonElement value;

    public GuiAction(UUID viewInstanceId, String componentId, long actionSeq, JsonElement value) {
        this.viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        this.componentId = GuiAction.normalizeId(componentId);
        if (actionSeq <= 0L) {
            throw new IllegalArgumentException("actionSeq must be positive");
        }
        this.actionSeq = actionSeq;
        this.value = value == null ? JsonNull.INSTANCE : value.deepCopy();
    }

    public JsonElement value() {
        return this.value.deepCopy();
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", this.viewInstanceId.toString());
        obj.addProperty("componentId", this.componentId);
        obj.addProperty("actionSeq", this.actionSeq);
        obj.add("value", this.value.deepCopy());
        return obj;
    }

    public static GuiAction parse(Envelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        if (!"gui_action".equals(envelope.type())) {
            throw new IllegalArgumentException("envelope type must be gui_action");
        }
        if (!"button".equals(envelope.subType())) {
            throw new IllegalArgumentException("envelope subtype must be button");
        }
        return GuiAction.parse(envelope.data());
    }

    public static GuiAction parse(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI action data must be an object");
        }
        JsonObject obj = element.getAsJsonObject();
        try {
            String viewInstanceId = GuiAction.stringField(obj, "viewInstanceId");
            String componentId = GuiAction.stringField(obj, "componentId");
            JsonElement seq = obj.get("actionSeq");
            if (seq == null || !seq.isJsonPrimitive() || !seq.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("actionSeq must be an integer");
            }
            long actionSeq = seq.getAsLong();
            return new GuiAction(UUID.fromString(viewInstanceId), componentId, actionSeq,
                    obj.has("value") ? obj.get("value") : JsonNull.INSTANCE);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("invalid GUI action data", e);
        }
    }

    public UUID viewInstanceId() {
        return this.viewInstanceId;
    }

    public String componentId() {
        return this.componentId;
    }

    public long actionSeq() {
        return this.actionSeq;
    }

    private static String stringField(JsonObject obj, String key) {
        JsonElement field = obj.get(key);
        if (field == null || !field.isJsonPrimitive() || !field.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(key + " must be a string");
        }
        return field.getAsString();
    }

    private static String normalizeId(String id) {
        Objects.requireNonNull(id, "componentId");
        id = id.trim();
        if (id.isEmpty()) {
            throw new IllegalArgumentException("componentId must not be blank");
        }
        return id;
    }
}

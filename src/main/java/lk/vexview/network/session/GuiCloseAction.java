package lk.vexview.network.session;

import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.Envelope;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * A parsed V3 GUI close action envelope.
 */
public final class GuiCloseAction {
    private final UUID viewInstanceId;
    private final long actionSeq;

    public GuiCloseAction(UUID viewInstanceId, long actionSeq) {
        this.viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        if (actionSeq <= 0L) {
            throw new IllegalArgumentException("actionSeq must be positive");
        }
        this.actionSeq = actionSeq;
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", this.viewInstanceId.toString());
        obj.addProperty("actionSeq", this.actionSeq);
        return obj;
    }

    public static GuiCloseAction parse(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI close data must be an object");
        }
        JsonObject obj = element.getAsJsonObject();
        JsonElement viewInstanceId = obj.get("viewInstanceId");
        JsonElement actionSeq = obj.get("actionSeq");
        if (!(viewInstanceId != null && viewInstanceId.isJsonPrimitive() && viewInstanceId.getAsJsonPrimitive().isString()
                && actionSeq != null && actionSeq.isJsonPrimitive() && actionSeq.getAsJsonPrimitive().isNumber())) {
            throw new IllegalArgumentException("invalid GUI close data");
        }
        try {
            return new GuiCloseAction(UUID.fromString(viewInstanceId.getAsString()), actionSeq.getAsLong());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("invalid GUI close data", e);
        }
    }

    public static GuiCloseAction parse(Envelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        if (!"gui_close".equals(envelope.type())) {
            throw new IllegalArgumentException("envelope type must be gui_close");
        }
        if (!"screen".equals(envelope.subType())) {
            throw new IllegalArgumentException("envelope subtype must be screen");
        }
        return GuiCloseAction.parse(envelope.data());
    }

    public UUID viewInstanceId() {
        return this.viewInstanceId;
    }

    public long actionSeq() {
        return this.actionSeq;
    }
}

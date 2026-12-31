package lk.vexview.network.session;

import java.util.Objects;
import lk.vexview.core.protocol.v3.Envelope;
import com.google.gson.JsonElement;

/**
 * A parsed V3 GUI input action (checkbox / text field / text area).
 */
public final class GuiInputAction {
    private final String subType;
    private final GuiAction action;

    public GuiInputAction(String subType, GuiAction action) {
        this.subType = GuiInputAction.normalizeSubType(subType);
        this.action = Objects.requireNonNull(action, "action");
    }

    public static GuiInputAction parse(Envelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        if (!"gui_action".equals(envelope.type())) {
            throw new IllegalArgumentException("envelope type must be gui_action");
        }
        return new GuiInputAction(envelope.subType(), GuiAction.parse(envelope.data()));
    }

    public JsonElement value() {
        return this.action.value();
    }

    public String subType() {
        return this.subType;
    }

    public GuiAction action() {
        return this.action;
    }

    private static String normalizeSubType(String subType) {
        Objects.requireNonNull(subType, "subType");
        subType = subType.trim();
        if (!(subType.equals("checkbox") || subType.equals("text_field") || subType.equals("text_area"))) {
            throw new IllegalArgumentException("unsupported GUI input subtype: " + subType);
        }
        return subType;
    }
}

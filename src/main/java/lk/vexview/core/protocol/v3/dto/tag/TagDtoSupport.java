package lk.vexview.core.protocol.v3.dto.tag;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;

final class TagDtoSupport {
    private TagDtoSupport() {
    }

    static double requireFinite(double value, String label) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(label + " must be finite");
        }
        return value;
    }

    static ComponentDto normalizeComponent(ComponentDto component) {
        Objects.requireNonNull(component, "component");
        if (component instanceof ComponentDto.Generic) {
            return component;
        }
        return ComponentDto.of(component.kind(), component.id(), component.data());
    }

    static JsonObject writeComponent(ComponentDto component) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("kind", component.kind());
        jsonObject.addProperty("id", component.id());
        jsonObject.add("data", component.data());
        return jsonObject;
    }
}

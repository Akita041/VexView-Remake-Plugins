package lk.vexview.core.protocol.v3.dto.tag;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;

public record HudTagDto(String id, ComponentDto component, int z, int durationTicks, Double anchorX, Double anchorY,
                        boolean rotate) {
    public HudTagDto {
        id = ComponentDto.validateId(id);
        component = TagDtoSupport.normalizeComponent(component);
        if ((anchorX == null) != (anchorY == null)) {
            throw new IllegalArgumentException("anchorX and anchorY must both be present or both be absent");
        }
        if (anchorX != null) {
            validateAnchor(anchorX, "anchorX");
            validateAnchor(anchorY, "anchorY");
        }
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", this.id);
        jsonObject.add("component", TagDtoSupport.writeComponent(this.component));
        jsonObject.addProperty("z", this.z);
        jsonObject.addProperty("durationTicks", this.durationTicks);
        jsonObject.addProperty("rotate", this.rotate);
        if (this.anchorX != null) {
            jsonObject.addProperty("anchorX", BigDecimal.valueOf(this.anchorX));
            jsonObject.addProperty("anchorY", BigDecimal.valueOf(this.anchorY));
        }
        return jsonObject;
    }

    private static void validateAnchor(double value, String label) {
        TagDtoSupport.requireFinite(value, label);
        if (value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(label + " must be in [0,1]");
        }
    }
}

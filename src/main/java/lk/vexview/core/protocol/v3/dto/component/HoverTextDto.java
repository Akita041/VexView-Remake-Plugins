package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.VexHoverText;

public record HoverTextDto(String id, int x, int y, int width, int height, List<String> lines, int showDelay,
                           String color) implements ComponentDto {
    public HoverTextDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "hover_text");
        ArrayList<String> normalized = new ArrayList<>();
        if (lines != null) {
            for (Object line : lines) {
                normalized.add(DtoSupport.nullToEmpty(String.valueOf(line)));
            }
        }
        lines = List.copyOf(normalized);
        if (showDelay < 0) {
            throw new IllegalArgumentException("hover showDelay must be non-negative");
        }
        color = DtoSupport.nullToEmpty(color);
    }

    @Override
    public String kind() {
        return "hover_text";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        JsonArray jsonArray = new JsonArray();
        for (String line : this.lines) {
            jsonArray.add(line);
        }
        jsonObject.add("lines", jsonArray);
        jsonObject.addProperty("showDelay", this.showDelay);
        jsonObject.addProperty("color", this.color);
        return jsonObject;
    }

    public static HoverTextDto from(VexHoverText component) {
        Objects.requireNonNull(component, "component");
        return new HoverTextDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getLines(), component.getShowDelay(), component.getColor());
    }
}

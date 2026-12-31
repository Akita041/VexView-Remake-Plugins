package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.VexTextArea;

public record TextAreaDto(String id, int x, int y, int width, int height, String placeholder, int maxLength, int rows,
                          String value, boolean focused, String mainColor, String sideColor) implements ComponentDto {
    public TextAreaDto {
        id = ComponentDto.validateId(id);
        if (width < 0 || height < 0 || maxLength < 0 || rows < 0) {
            throw new IllegalArgumentException("textarea dimensions/length/rows must be non-negative");
        }
        placeholder = DtoSupport.nullToEmpty(placeholder);
        value = DtoSupport.nullToEmpty(value);
        mainColor = DtoSupport.nullToEmpty(mainColor);
        sideColor = DtoSupport.nullToEmpty(sideColor);
    }

    @Override
    public String kind() {
        return "text_area";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("x", this.x);
        jsonObject.addProperty("y", this.y);
        jsonObject.addProperty("width", this.width);
        jsonObject.addProperty("height", this.height);
        jsonObject.addProperty("placeholder", this.placeholder);
        jsonObject.addProperty("maxLength", this.maxLength);
        jsonObject.addProperty("rows", this.rows);
        jsonObject.addProperty("value", this.value);
        jsonObject.addProperty("focused", this.focused);
        jsonObject.addProperty("mainColor", this.mainColor);
        jsonObject.addProperty("sideColor", this.sideColor);
        return jsonObject;
    }

    public static TextAreaDto from(VexTextArea component) {
        Objects.requireNonNull(component, "component");
        return new TextAreaDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getPlaceholder(), component.getMaxLength(), component.getRows(),
                component.getValue(), component.isFocused(), component.getMainColor(), component.getSideColor());
    }
}

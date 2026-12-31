package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.VexTextField;

public record TextFieldDto(String id, int x, int y, int width, int height, String placeholder, int maxLength,
                           String value, boolean focused, boolean masked, String mainColor,
                           String sideColor) implements ComponentDto {
    public TextFieldDto {
        id = ComponentDto.validateId(id);
        if (width < 0 || height < 0 || maxLength < 0) {
            throw new IllegalArgumentException("textfield dimensions/length must be non-negative");
        }
        placeholder = DtoSupport.nullToEmpty(placeholder);
        value = DtoSupport.nullToEmpty(value);
        mainColor = DtoSupport.nullToEmpty(mainColor);
        sideColor = DtoSupport.nullToEmpty(sideColor);
    }

    @Override
    public String kind() {
        return "text_field";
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
        jsonObject.addProperty("value", this.value);
        jsonObject.addProperty("focused", this.focused);
        jsonObject.addProperty("masked", this.masked);
        if (!this.mainColor.isEmpty()) {
            jsonObject.addProperty("mainColor", this.mainColor);
        }
        if (!this.sideColor.isEmpty()) {
            jsonObject.addProperty("sideColor", this.sideColor);
        }
        return jsonObject;
    }

    public static TextFieldDto from(VexTextField component) {
        Objects.requireNonNull(component, "component");
        return new TextFieldDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getPlaceholder(), component.getMaxLength(), component.getValue(),
                component.isFocused(), component.isMasked(), component.getMainColor(), component.getSideColor());
    }
}

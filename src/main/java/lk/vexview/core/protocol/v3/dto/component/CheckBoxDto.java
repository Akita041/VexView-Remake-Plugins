package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.VexCheckBox;

public record CheckBoxDto(String id, int x, int y, int width, int height, String text, boolean checked,
                          String checkColor, String checkedUrl, String uncheckedUrl) implements ComponentDto {
    public CheckBoxDto {
        id = ComponentDto.validateId(id);
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("checkbox width/height must be non-negative");
        }
        text = DtoSupport.nullToEmpty(text);
        checkColor = DtoSupport.nullToEmpty(checkColor);
        checkedUrl = DtoSupport.nullToEmpty(checkedUrl);
        uncheckedUrl = DtoSupport.nullToEmpty(uncheckedUrl);
    }

    @Override
    public String kind() {
        return "checkbox";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("x", this.x);
        jsonObject.addProperty("y", this.y);
        jsonObject.addProperty("width", this.width);
        jsonObject.addProperty("height", this.height);
        jsonObject.addProperty("text", this.text);
        jsonObject.addProperty("checked", this.checked);
        jsonObject.addProperty("checkColor", this.checkColor);
        jsonObject.addProperty("checkedUrl", this.checkedUrl);
        jsonObject.addProperty("uncheckedUrl", this.uncheckedUrl);
        return jsonObject;
    }

    public static CheckBoxDto from(VexCheckBox component) {
        Objects.requireNonNull(component, "component");
        return new CheckBoxDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getText(), component.isChecked(), component.getCheckColor(),
                component.getCheckedUrl(), component.getUncheckedUrl());
    }
}

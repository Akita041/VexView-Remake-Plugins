package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.button.VexButton;

public record ButtonDto(String id, int x, int y, int width, int height, String name, String text, String normalUrl,
                        String hoverUrl, String disabledUrl, boolean enabled, String webUrl, String hoverText,
                        String function) implements ComponentDto {
    public ButtonDto {
        id = ComponentDto.validateId(id);
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("button width/height must be non-negative");
        }
        name = DtoSupport.nullToEmpty(name);
        text = DtoSupport.nullToEmpty(text);
        normalUrl = DtoSupport.nullToEmpty(normalUrl);
        hoverUrl = DtoSupport.nullToEmpty(hoverUrl);
        disabledUrl = DtoSupport.nullToEmpty(disabledUrl);
        webUrl = DtoSupport.nullToEmpty(webUrl);
        hoverText = DtoSupport.nullToEmpty(hoverText);
        function = DtoSupport.nullToEmpty(function);
    }

    @Override
    public String kind() {
        return "button";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("x", this.x);
        jsonObject.addProperty("y", this.y);
        jsonObject.addProperty("width", this.width);
        jsonObject.addProperty("height", this.height);
        jsonObject.addProperty("name", this.name);
        jsonObject.addProperty("text", this.text);
        jsonObject.addProperty("normalUrl", this.normalUrl);
        jsonObject.addProperty("hoverUrl", this.hoverUrl);
        jsonObject.addProperty("disabledUrl", this.disabledUrl);
        jsonObject.addProperty("enabled", this.enabled);
        jsonObject.addProperty("webUrl", this.webUrl);
        jsonObject.addProperty("hoverText", this.hoverText);
        jsonObject.addProperty("function", this.function);
        return jsonObject;
    }

    public static ButtonDto from(VexButton component) {
        Objects.requireNonNull(component, "component");
        return new ButtonDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getName(), component.getText(), component.getNormalUrl(),
                component.getHoverUrl(), component.getDisabledUrl(), component.isEnabled(), component.getWebUrl(),
                component.getHoverText(), component.getFunction());
    }
}

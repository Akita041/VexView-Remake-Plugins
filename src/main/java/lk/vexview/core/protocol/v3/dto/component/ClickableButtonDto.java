package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.button.VexClickableButton;

public record ClickableButtonDto(String id, int x, int y, int width, int height, String text, String hoverText,
                                 String imageUrl, String url3, boolean clickable, String webUrl) implements ComponentDto {
    public ClickableButtonDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "clickable_button");
        text = DtoSupport.nullToEmpty(text);
        hoverText = DtoSupport.nullToEmpty(hoverText);
        imageUrl = DtoSupport.nullToEmpty(imageUrl);
        url3 = DtoSupport.nullToEmpty(url3);
        webUrl = DtoSupport.nullToEmpty(webUrl);
    }

    @Override
    public String kind() {
        return "clickable_button";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("text", this.text);
        jsonObject.addProperty("hoverText", this.hoverText);
        jsonObject.addProperty("imageUrl", this.imageUrl);
        jsonObject.addProperty("url3", this.url3);
        jsonObject.addProperty("clickable", this.clickable);
        jsonObject.addProperty("webUrl", this.webUrl);
        return jsonObject;
    }

    public static ClickableButtonDto from(VexClickableButton component) {
        Objects.requireNonNull(component, "component");
        return new ClickableButtonDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getText(), component.getHoverText(), component.getImageUrl(),
                component.getUrl3(), component.isClickable(), component.getWebUrl());
    }
}

package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.VexBase64Image;

public record Base64ImageDto(String id, int x, int y, int width, int height, String base64Data, int imageWidth,
                             int imageHeight) implements ComponentDto {
    public Base64ImageDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "base64_image");
        base64Data = DtoSupport.nullToEmpty(base64Data);
        if (imageWidth < 0 || imageHeight < 0) {
            throw new IllegalArgumentException("image source dimensions must be non-negative");
        }
    }

    @Override
    public String kind() {
        return "base64_image";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("data", this.base64Data);
        jsonObject.addProperty("imageWidth", this.imageWidth);
        jsonObject.addProperty("imageHeight", this.imageHeight);
        return jsonObject;
    }

    public static Base64ImageDto from(VexBase64Image component) {
        Objects.requireNonNull(component, "component");
        return new Base64ImageDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getBase64Data(), component.getImageWidth(), component.getImageHeight());
    }
}

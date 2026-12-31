package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.VexImage;

public record ImageDto(String id, int x, int y, int width, int height, String url, int imageWidth,
                       int imageHeight) implements ComponentDto {
    public ImageDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "image");
        url = DtoSupport.nullToEmpty(url);
        if (imageWidth < 0 || imageHeight < 0) {
            throw new IllegalArgumentException("image source dimensions must be non-negative");
        }
    }

    @Override
    public String kind() {
        return "image";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("url", this.url);
        jsonObject.addProperty("imageWidth", this.imageWidth);
        jsonObject.addProperty("imageHeight", this.imageHeight);
        return jsonObject;
    }

    public static ImageDto from(VexImage component) {
        Objects.requireNonNull(component, "component");
        return new ImageDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getUrl(), component.getImageWidth(), component.getImageHeight());
    }
}

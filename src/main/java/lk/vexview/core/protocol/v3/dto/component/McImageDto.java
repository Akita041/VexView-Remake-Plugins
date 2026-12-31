package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.VexMcImage;

public record McImageDto(String id, int x, int y, int width, int height, String textureLocation, int imageWidth,
                         int imageHeight, int u, int v, int cropWidth, int cropHeight) implements ComponentDto {
    public McImageDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "mc_image");
        textureLocation = DtoSupport.nullToEmpty(textureLocation);
        if (imageWidth < 0 || imageHeight < 0 || u < 0 || v < 0 || cropWidth < 0 || cropHeight < 0) {
            throw new IllegalArgumentException("image source dimensions and crop region must be non-negative");
        }
    }

    @Override
    public String kind() {
        return "mc_image";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("location", this.textureLocation);
        jsonObject.addProperty("imageWidth", this.imageWidth);
        jsonObject.addProperty("imageHeight", this.imageHeight);
        if (this.u != 0 || this.v != 0 || this.cropWidth != this.width || this.cropHeight != this.height) {
            jsonObject.addProperty("u", this.u);
            jsonObject.addProperty("v", this.v);
            jsonObject.addProperty("cropWidth", this.cropWidth);
            jsonObject.addProperty("cropHeight", this.cropHeight);
        }
        return jsonObject;
    }

    public static McImageDto from(VexMcImage component) {
        Objects.requireNonNull(component, "component");
        int cropWidth = component.getCropWidth() > 0 ? component.getCropWidth() : component.getWidth();
        int cropHeight = component.getCropHeight() > 0 ? component.getCropHeight() : component.getHeight();
        return new McImageDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getTextureLocation(), component.getImageWidth(),
                component.getImageHeight(), component.getU(), component.getV(), cropWidth, cropHeight);
    }
}

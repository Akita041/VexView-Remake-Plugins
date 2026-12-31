package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.misc.VexSplitImage;

public record SplitImageDto(String id, int x, int y, int width, int height, String url, int sliceLeft, int sliceTop,
                            int sliceRight, int sliceBottom, int sourceWidth, int sourceHeight,
                            boolean cropped) implements ComponentDto {
    public SplitImageDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "split_image");
        url = DtoSupport.nullToEmpty(url);
        if (sliceLeft < 0 || sliceTop < 0 || sliceRight < 0 || sliceBottom < 0 || sourceWidth < 0 || sourceHeight < 0) {
            throw new IllegalArgumentException("split image slices/source dimensions must be non-negative");
        }
    }

    @Override
    public String kind() {
        return "split_image";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("url", this.url);
        jsonObject.addProperty("sliceLeft", this.sliceLeft);
        jsonObject.addProperty("sliceTop", this.sliceTop);
        jsonObject.addProperty("sliceRight", this.sliceRight);
        jsonObject.addProperty("sliceBottom", this.sliceBottom);
        jsonObject.addProperty("sourceWidth", this.sourceWidth);
        jsonObject.addProperty("sourceHeight", this.sourceHeight);
        if (this.cropped) {
            jsonObject.addProperty("cropped", Boolean.TRUE);
        }
        return jsonObject;
    }

    public static SplitImageDto from(VexSplitImage component) {
        Objects.requireNonNull(component, "component");
        return new SplitImageDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getUrl(), component.getSliceLeft(), component.getSliceTop(),
                component.getSliceRight(), component.getSliceBottom(), component.getSourceWidth(),
                component.getSourceHeight(), component.isCropped());
    }
}

package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.VexGifImage;

public record GifImageDto(String id, int x, int y, int width, int height, String url, int frames, int delay,
                          int imageWidth, int imageHeight) implements ComponentDto {
    public GifImageDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "gif_image");
        url = DtoSupport.nullToEmpty(url);
        if (frames < 0 || delay < 0 || imageWidth < 0 || imageHeight < 0) {
            throw new IllegalArgumentException("gif frame/delay/dimensions must be non-negative");
        }
    }

    @Override
    public String kind() {
        return "gif_image";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("url", this.url);
        jsonObject.addProperty("frames", this.frames);
        jsonObject.addProperty("delay", this.delay);
        jsonObject.addProperty("imageWidth", this.imageWidth);
        jsonObject.addProperty("imageHeight", this.imageHeight);
        return jsonObject;
    }

    public static GifImageDto from(VexGifImage component) {
        Objects.requireNonNull(component, "component");
        return new GifImageDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getUrl(), component.getFrames(), component.getDelay(),
                component.getImageWidth(), component.getImageHeight());
    }
}

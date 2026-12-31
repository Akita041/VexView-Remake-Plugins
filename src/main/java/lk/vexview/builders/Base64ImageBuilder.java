package lk.vexview.builders;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import javax.imageio.ImageIO;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexImage;
import lk.vexview.gui.components.expand.VexBase64Image;
import lk.vexview.hud.VexBase64ImageShow;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexGifImageTag;
import lk.vexview.tag.components.VexTag;

public class Base64ImageBuilder extends ImageBuilder {
    protected String id;
    protected VexHoverText hover;
    protected InputStream source;

    protected Base64ImageBuilder() {
    }

    static Base64ImageBuilder fromImageBuilder(ImageBuilder imageBuilder) {
        Base64ImageBuilder base64ImageBuilder = new Base64ImageBuilder();
        imageBuilder.copyImageStateTo(base64ImageBuilder, null);
        return base64ImageBuilder;
    }

    public Base64ImageBuilder source(InputStream inputStream) {
        this.source = Objects.requireNonNull(inputStream, "Image source cannot be null.");
        return this;
    }

    public Base64ImageBuilder source(byte[] imageBytes) {
        Objects.requireNonNull(imageBytes, "Image source cannot be null.");
        return this.source(new ByteArrayInputStream(imageBytes));
    }

    public Base64ImageBuilder source(BufferedImage bufferedImage, String format) throws IOException {
        Objects.requireNonNull(bufferedImage, "Image source cannot be null.");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(Math.max(32, bufferedImage.getWidth() * bufferedImage.getHeight()));
        if (!ImageIO.write((RenderedImage)bufferedImage, format == null ? "jpg" : format, byteArrayOutputStream)) {
            throw new IOException("不支持的图片格式: " + format);
        }
        return this.source(byteArrayOutputStream.toByteArray());
    }

    @Override
    public Base64ImageBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public Base64ImageBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public Base64ImageBuilder id(String id) {
        this.id = id;
        return this;
    }

    @Override
    public Base64ImageBuilder size(int width, int height) {
        super.size(width, height);
        return this;
    }

    @Override
    public Base64ImageBuilder imageSize(int imageWidth, int imageHeight) {
        return this.size(imageWidth, imageHeight);
    }

    @Override
    @Deprecated
    public Base64ImageBuilder background(String backgroundUrl) {
        return this;
    }

    @Override
    public Base64ImageBuilder base64() {
        return this;
    }

    @Override
    @Deprecated
    public VexImage build() {
        throw new UnsupportedOperationException("请使用 image() 构建 Base64 图片");
    }

    @Override
    protected VexImage build0() {
        throw new UnsupportedOperationException("请使用 image() 构建 Base64 图片");
    }

    public VexBase64Image image() throws IOException {
        Objects.requireNonNull(this.source, "Base64 Image Source unset.");
        try (InputStream inputStream = this.source;){
            VexBase64Image vexBase64Image = this.hover == null ? new VexBase64Image(inputStream, this.id, this.xOffset, this.yOffset, this.width, this.height) : new VexBase64Image(inputStream, this.id, this.xOffset, this.yOffset, this.width, this.height, this.hover);
            return vexBase64Image;
        }
    }

    @Override
    public Base64ImageBuilder copy(Locator locator) {
        Base64ImageBuilder base64ImageBuilder = new Base64ImageBuilder();
        this.copyImageStateTo(base64ImageBuilder, locator);
        base64ImageBuilder.id = this.id;
        base64ImageBuilder.hover = this.hover;
        base64ImageBuilder.source = this.source;
        return base64ImageBuilder;
    }

    @Override
    public Base64ImageBuilder hover(VexHoverText vexHoverText) {
        this.hover = vexHoverText;
        return this;
    }

    @Override
    public VexBase64ImageShow toHUD(String id, int time, int z) {
        try {
            if (id != null) {
                this.id = id;
            }
            return new VexBase64ImageShow(time, z, this.image());
        }
        catch (IOException ioException) {
            throw new IllegalStateException("无法构建 Base64 HUD 图片", ioException);
        }
    }

    @Override
    public VexTag toTag(String id, double x, double y, double z, float displayWidth, float displayHeight, TagDirection tagDirection) {
        throw new UnsupportedOperationException("Base64 图片不支持 Tag");
    }

    @Override
    public VexGifImageTag toGifTag(String id, double x, double y, double z, float displayWidth, float displayHeight, TagDirection tagDirection) {
        throw new UnsupportedOperationException("Base64 图片不支持 GIF Tag");
    }
}


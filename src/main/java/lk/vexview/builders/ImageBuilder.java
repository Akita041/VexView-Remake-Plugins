package lk.vexview.builders;

import java.util.Objects;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexImage;
import lk.vexview.gui.components.expand.VexGifImage;
import lk.vexview.hud.VexImageShow;
import lk.vexview.hud.VexShow;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexGifImageTag;
import lk.vexview.tag.components.VexImageTag;
import lk.vexview.tag.components.VexTag;

public class ImageBuilder extends Locator {
    protected int width;
    protected int height;
    protected String background;
    protected int imageWidth;
    protected int imageHeight;
    protected VexHoverText hover;

    protected ImageBuilder() {
    }

    public static ImageBuilder builder() {
        return new ImageBuilder();
    }

    public ImageBuilder imageSize(int imageWidth, int imageHeight) {
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        return this;
    }

    @Override
    public ImageBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public ImageBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public ImageBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public ImageBuilder background(String backgroundUrl) {
        this.background = backgroundUrl;
        return this;
    }

    public ImageBuilder hover(VexHoverText vexHoverText) {
        this.hover = vexHoverText;
        return this;
    }

    public VexImage build() {
        VexImage vexImage = this.build0();
        if (this.hover != null) {
            vexImage.setHover(this.hover);
        }
        return vexImage;
    }

    protected VexImage build0() {
        return new VexImage(this.background, this.xOffset, this.yOffset, this.width, this.height);
    }

    @Override
    public ImageBuilder copy(Locator locator) {
        ImageBuilder imageBuilder = new ImageBuilder();
        this.copyImageStateTo(imageBuilder, locator);
        return imageBuilder;
    }

    protected final void copyImageStateTo(ImageBuilder imageBuilder, Locator locator) {
        this.copyLocationTo(imageBuilder, locator);
        imageBuilder.width = this.width;
        imageBuilder.height = this.height;
        imageBuilder.background = this.background;
        imageBuilder.imageWidth = this.imageWidth;
        imageBuilder.imageHeight = this.imageHeight;
        imageBuilder.hover = this.hover;
    }

    public VexGifImage gif(int interval) {
        VexGifImage vexGifImage = new VexGifImage(this.background, this.xOffset, this.yOffset, this.width, this.height, interval);
        if (this.hover != null) {
            vexGifImage.setHover(this.hover);
        }
        return vexGifImage;
    }

    public Base64ImageBuilder base64() {
        return Base64ImageBuilder.fromImageBuilder(this);
    }

    public SplitImageBuilder split() {
        return SplitImageBuilder.fromImageBuilder(this, false);
    }

    public SplitImageBuilder mcImage() {
        return SplitImageBuilder.fromImageBuilder(this, true);
    }

    public VexShow toHUD(String id, int time, int z) {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexImageShow(id, this.background, this.xOffset, this.yOffset, z, this.imageWidth, this.imageHeight, this.width, this.height, time);
    }

    public VexTag toTag(String id, double x, double y, double z, float displayWidth, float displayHeight, TagDirection tagDirection) {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexImageTag(id, x, y, z, this.background, this.imageWidth, this.imageHeight, displayWidth, displayHeight, tagDirection);
    }

    public VexGifImageTag toGifTag(String id, double x, double y, double z, float displayWidth, float displayHeight, TagDirection tagDirection) {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexGifImageTag(id, x, y, z, this.background, this.imageWidth, this.imageHeight, displayWidth, displayHeight, tagDirection);
    }
}


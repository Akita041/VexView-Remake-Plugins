package lk.vexview.builders;

import java.util.Objects;
import lk.vexview.gui.components.expand.VexGifImage;
import lk.vexview.gui.components.expand.VexMcImage;
import lk.vexview.gui.components.expand.VexSplitImage;
import lk.vexview.hud.VexMcImageShow;
import lk.vexview.hud.VexSplitImageShow;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexMcImageTag;
import lk.vexview.tag.components.VexSpiltImageTag;

public class SplitImageBuilder extends ImageBuilder {
    protected int splitYOffset;
    protected int splitXOffset;
    protected int splitWidth;
    protected int splitHeight;

    protected SplitImageBuilder() {
    }

    static SplitImageBuilder fromImageBuilder(ImageBuilder imageBuilder, boolean minecraftImage) {
        SplitImageBuilder splitImageBuilder = minecraftImage ? new McImageBuilder() : new SplitImageBuilder();
        imageBuilder.copyImageStateTo(splitImageBuilder, null);
        if (imageBuilder instanceof SplitImageBuilder source) {
            splitImageBuilder.splitYOffset = source.splitYOffset;
            splitImageBuilder.splitXOffset = source.splitXOffset;
            splitImageBuilder.splitWidth = source.splitWidth;
            splitImageBuilder.splitHeight = source.splitHeight;
        }
        return splitImageBuilder;
    }

    public SplitImageBuilder splitOffset(int u, int v) {
        this.splitXOffset = u;
        this.splitYOffset = v;
        return this;
    }

    @Override
    public SplitImageBuilder mcImage() {
        return SplitImageBuilder.fromImageBuilder(this, true);
    }

    @Override
    public SplitImageBuilder split() {
        return this;
    }

    public SplitImageBuilder splitSize(int cropWidth, int cropHeight) {
        this.splitWidth = cropWidth;
        this.splitHeight = cropHeight;
        return this;
    }

    @Override
    public SplitImageBuilder imageSize(int imageWidth, int imageHeight) {
        super.imageSize(imageWidth, imageHeight);
        return this;
    }

    @Override
    protected VexSplitImage build0() {
        return new VexSplitImage(this.background, this.xOffset, this.yOffset, this.splitXOffset, this.splitYOffset, this.width, this.height, this.splitWidth, this.splitHeight, this.imageWidth, this.imageHeight);
    }

    @Override
    public VexSplitImageShow toHUD(String id, int time, int z) {
        return new VexSplitImageShow(id, this.background, this.xOffset, this.yOffset, z, this.imageWidth, this.imageHeight, this.width, this.height, time, this.splitWidth, this.splitHeight, this.splitXOffset, this.splitYOffset);
    }

    @Override
    public VexSpiltImageTag toTag(String id, double x, double y, double z, float displayWidth, float displayHeight, TagDirection tagDirection) {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexSpiltImageTag(id, this.background, x, y, z, this.imageWidth, this.imageHeight, displayWidth, displayHeight, this.splitWidth, this.splitHeight, this.splitXOffset, this.splitYOffset, tagDirection);
    }

    public VexMcImageTag toMcTag(String id, double x, double y, double z, float displayWidth, float displayHeight, TagDirection tagDirection) {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexMcImageTag(id, this.background, x, y, z, this.imageWidth, this.imageHeight, displayWidth, displayHeight, this.splitWidth, this.splitHeight, this.splitXOffset, this.splitYOffset, tagDirection);
    }

    public VexMcImageShow toMcHUD(String id, int time, int z) {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexMcImageShow(id, this.background, this.xOffset, this.yOffset, z, this.imageWidth, this.imageHeight, this.width, this.height, time, this.splitWidth, this.splitHeight, this.splitXOffset, this.splitYOffset);
    }

    public VexMcImage buildMc() {
        Objects.requireNonNull(this.background, "Image Address unset");
        return new VexMcImage(this.background, this.xOffset, this.yOffset, this.splitXOffset, this.splitYOffset, this.width, this.height, this.splitWidth, this.splitHeight, this.imageWidth, this.imageHeight);
    }

    @Override
    public SplitImageBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public SplitImageBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    @Override
    public SplitImageBuilder size(int width, int height) {
        super.size(width, height);
        return this;
    }

    @Override
    public SplitImageBuilder background(String backgroundUrl) {
        super.background(backgroundUrl);
        return this;
    }

    @Override
    public Base64ImageBuilder base64() {
        throw new UnsupportedOperationException("SplitImage 不能转换为 Base64 图片");
    }

    @Override
    public VexGifImage gif(int interval) {
        throw new UnsupportedOperationException("SplitImage 不支持 GIF 图片");
    }

    @Override
    public SplitImageBuilder copy(Locator locator) {
        SplitImageBuilder splitImageBuilder = this instanceof McImageBuilder ? new McImageBuilder() : new SplitImageBuilder();
        this.copyImageStateTo(splitImageBuilder, locator);
        splitImageBuilder.splitYOffset = this.splitYOffset;
        splitImageBuilder.splitXOffset = this.splitXOffset;
        splitImageBuilder.splitWidth = this.splitWidth;
        splitImageBuilder.splitHeight = this.splitHeight;
        return splitImageBuilder;
    }

    static final class McImageBuilder extends SplitImageBuilder {
        McImageBuilder() {
        }

        @Override
        public final SplitImageBuilder split() {
            throw new UnsupportedOperationException("MCImage 不能转换为普通 SplitImage");
        }

        @Override
        protected final VexSplitImage build0() {
            return this.buildMc();
        }

        @Override
        public final SplitImageBuilder mcImage() {
            return this;
        }
    }
}


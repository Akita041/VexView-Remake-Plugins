package lk.vexview.core.perfuilder;

import lk.vexview.core.component.misc.VexSplitImage;

public class SplitImageBuilder {
    private final VexSplitImage component;

    public SplitImageBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexSplitImage(id, x, y, width, height);
    }

    public SplitImageBuilder url(String url) {
        this.component.setUrl(url);
        return this;
    }

    public SplitImageBuilder sliceLeft(int sliceLeft) {
        this.component.setSliceLeft(sliceLeft);
        return this;
    }

    public SplitImageBuilder sliceTop(int sliceTop) {
        this.component.setSliceTop(sliceTop);
        return this;
    }

    public SplitImageBuilder sliceRight(int sliceRight) {
        this.component.setSliceRight(sliceRight);
        return this;
    }

    public SplitImageBuilder sliceBottom(int sliceBottom) {
        this.component.setSliceBottom(sliceBottom);
        return this;
    }

    public SplitImageBuilder sourceWidth(int sourceWidth) {
        this.component.setSourceWidth(sourceWidth);
        return this;
    }

    public SplitImageBuilder sourceHeight(int sourceHeight) {
        this.component.setSourceHeight(sourceHeight);
        return this;
    }

    public VexSplitImage build() {
        return this.component;
    }
}


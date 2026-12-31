package lk.vexview.core.perfuilder;

import lk.vexview.core.component.image.VexImage;

public class ImageBuilder {
    private final VexImage component;

    public ImageBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexImage(id, x, y, width, height);
    }

    public ImageBuilder url(String url) {
        this.component.setUrl(url);
        return this;
    }

    public ImageBuilder sourceWidth(int sourceWidth) {
        this.component.setImageWidth(sourceWidth);
        return this;
    }

    public ImageBuilder sourceHeight(int sourceHeight) {
        this.component.setImageHeight(sourceHeight);
        return this;
    }

    public VexImage build() {
        return this.component;
    }
}


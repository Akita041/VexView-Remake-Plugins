package lk.vexview.core.perfuilder;

import lk.vexview.core.component.image.VexGifImage;

public class GifImageBuilder {
    private final VexGifImage component;

    public GifImageBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexGifImage(id, x, y, width, height);
    }

    public GifImageBuilder url(String url) {
        this.component.setUrl(url);
        return this;
    }

    public GifImageBuilder frames(int frames) {
        this.component.setFrames(frames);
        return this;
    }

    public GifImageBuilder delay(int delay) {
        this.component.setDelay(delay);
        return this;
    }

    public VexGifImage build() {
        return this.component;
    }
}


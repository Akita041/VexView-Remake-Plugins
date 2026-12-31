package lk.vexview.gui.components.expand;

import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexImage;

public class VexGifImage extends VexImage {
    public int interval;

    @Deprecated
    public VexGifImage(String url, int x, int y, int imageWidth, int imageHeight, int width, int height, VexHoverText vexHoverText) {
        super(url, x, y, width, height, vexHoverText);
    }

    @Deprecated
    public VexGifImage(String url, int x, int y, int imageWidth, int imageHeight, int width, int height, int interval, VexHoverText vexHoverText) {
        super(url, x, y, width, height, vexHoverText);
        this.interval = interval;
    }

    @Deprecated
    public VexGifImage(String url, int x, int y, int imageWidth, int imageHeight, int width, int height) {
        super(url, x, y, width, height);
    }

    public VexGifImage(String url, int x, int y, int width, int height, int interval) {
        super(url, x, y, width, height);
        this.interval = interval;
    }

    public VexGifImage(String url, int x, int y, int imageWidth, int imageHeight, int width, int height, int interval) {
        super(url, x, y, width, height);
        this.interval = interval;
    }

    @Override
    public String getType() {
        return "gifimage";
    }

    @Override
    public String getTypeTag() {
        return "gifimage";
    }
}


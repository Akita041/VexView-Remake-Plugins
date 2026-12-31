package lk.vexview.gui.components.expand;

import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexImage;

public class VexSplitImage extends VexImage {
    public int u;
    public int v;
    public int uWidth;
    public int vHeight;
    public int w;
    public int h;

    @Deprecated
    public VexSplitImage(String url, int x, int y, int u, int v, int width, int height, int cropWidth, int cropHeight, int imageWidth, int imageHeight, VexHoverText vexHoverText) {
        this(url, x, y, u, v, width, height, cropWidth, cropHeight, imageWidth, imageHeight);
        this.setHover(vexHoverText);
    }

    public VexSplitImage(String url, int x, int y, int u, int v, int width, int height, int cropWidth, int cropHeight, int imageWidth, int imageHeight) {
        super(url, x, y, width, height);
        this.u = u;
        this.v = v;
        this.uWidth = cropWidth;
        this.vHeight = cropHeight;
        this.w = imageWidth;
        this.h = imageHeight;
        this.setImageWidth(imageWidth);
        this.setImageHeight(imageHeight);
    }

    @Override
    public int getW() {
        return this.w;
    }

    @Override
    public int getH() {
        return this.h;
    }

    @Override
    public String getType() {
        return "spiltimage";
    }

    @Override
    public String getTypeTag() {
        return "spiltimage";
    }
}


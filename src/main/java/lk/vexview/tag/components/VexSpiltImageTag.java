package lk.vexview.tag.components;

import lk.vexview.tag.TagDirection;

public class VexSpiltImageTag extends VexTag {
    private int u;
    private int v;
    private int cropWidth;
    private int cropHeight;
    private String url;
    private int width;
    private int height;
    private float displayWidth;
    private float displayHeight;

    public VexSpiltImageTag(String id, String url, double x, double y, double z, int width, int height, float displayWidth, float displayHeight, int cropWidth, int cropHeight, int u, int v, TagDirection tagDirection) {
        super(x, y, z, tagDirection, id, "spiltimage");
        this.u = u;
        this.v = v;
        this.cropWidth = cropWidth;
        this.cropHeight = cropHeight;
        this.width = width;
        this.height = height;
        this.url = url;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
    }

    public String getUrl() {
        return this.url;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getuWidth() {
        return this.cropWidth;
    }

    public int getvHeight() {
        return this.cropHeight;
    }

    public int getU() {
        return this.u;
    }

    public int getV() {
        return this.v;
    }

    public float getXs() {
        return this.displayWidth;
    }

    public float getYs() {
        return this.displayHeight;
    }
}


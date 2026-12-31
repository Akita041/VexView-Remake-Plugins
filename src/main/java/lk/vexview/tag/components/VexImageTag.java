package lk.vexview.tag.components;

import lk.vexview.tag.TagDirection;

public class VexImageTag extends VexTag {
    private String url;
    private float displayWidth;
    private float displayHeight;
    private int width;
    private int height;

    @Deprecated
    public VexImageTag(int id, double x, double y, double z, String url, int width, int height, float displayWidth, float displayHeight, TagDirection tagDirection) {
        super(x, y, z, tagDirection, "" + id, "image");
        this.url = url;
        this.width = width;
        this.height = height;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
    }

    @Deprecated
    public VexImageTag(Object id, double x, double y, double z, String url, int width, int height, float displayWidth, float displayHeight, TagDirection tagDirection) {
        super(x, y, z, tagDirection, id.toString(), "image");
        System.err.println("注意，Tag的id只允许使用String类型，Object类型已不再使用！创建Tag的id已被更正为: " + id.toString());
        this.url = url;
        this.width = width;
        this.height = height;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
    }

    public VexImageTag(String id, double x, double y, double z, String url, int width, int height, float displayWidth, float displayHeight, TagDirection tagDirection) {
        super(x, y, z, tagDirection, id.toString(), "image");
        this.url = url;
        this.width = width;
        this.height = height;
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

    public float getXs() {
        return this.displayWidth;
    }

    public float getYs() {
        return this.displayHeight;
    }
}


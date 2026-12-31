package lk.vexview.tag.components;

import lk.vexview.tag.TagDirection;

public class VexGifImageTag extends VexImageTag {
    @Deprecated
    public VexGifImageTag(Object id, double x, double y, double z, String url, int width, int height, float displayWidth, float displayHeight, TagDirection tagDirection) {
        super(id.toString(), x, y, z, url, width, height, displayWidth, displayHeight, tagDirection);
        System.err.println("注意，Tag的id只允许使用String类型，Object类型已不再使用！创建Tag的id已被更正为: " + id.toString());
        this.type = "gifimage";
    }

    public VexGifImageTag(String id, double x, double y, double z, String url, int width, int height, float displayWidth, float displayHeight, TagDirection tagDirection) {
        super(id, x, y, z, url, width, height, displayWidth, displayHeight, tagDirection);
        this.type = "gifimage";
    }

    @Deprecated
    public VexGifImageTag(int id, double x, double y, double z, String url, int width, int height, float displayWidth, float displayHeight, TagDirection tagDirection) {
        super(id, x, y, z, url, width, height, displayWidth, displayHeight, tagDirection);
        this.type = "gifimage";
    }
}


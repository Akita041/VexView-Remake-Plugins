package lk.vexview.tag.components;

import lk.vexview.tag.TagDirection;

public class VexMcImageTag extends VexSpiltImageTag {
    public VexMcImageTag(String id, String url, double x, double y, double z, int width, int height, float displayWidth, float displayHeight, int cropWidth, int cropHeight, int u, int v, TagDirection tagDirection) {
        super(id, url, x, y, z, width, height, displayWidth, displayHeight, cropWidth, cropHeight, u, v, tagDirection);
        this.type = "mcimage";
    }
}


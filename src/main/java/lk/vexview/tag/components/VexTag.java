package lk.vexview.tag.components;

import lk.vexview.storage.TagStore;
import lk.vexview.tag.TagDirection;

public abstract class VexTag {
    public double x;
    public double y;
    public double z;
    private TagDirection direction;
    public String id;
    public String type;

    public VexTag(double x, double y, double z, TagDirection tagDirection, String id, String type) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.direction = tagDirection;
        this.id = id;
        this.type = type;
        TagStore.registerTag(id);
    }

    public String getType() {
        return this.type;
    }

    public TagDirection getTagDirection() {
        return this.direction;
    }

    public int getRealId() {
        return TagStore.getTagId(this.id);
    }
}

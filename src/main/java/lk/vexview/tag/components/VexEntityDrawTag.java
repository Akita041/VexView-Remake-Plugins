package lk.vexview.tag.components;

import lk.vexview.gui.components.VexEntityDraw;
import lk.vexview.tag.TagDirection;

public class VexEntityDrawTag extends VexTag {
    private VexEntityDraw entityDraw;

    public VexEntityDrawTag(double x, double y, double z, TagDirection tagDirection, String id, VexEntityDraw vexEntityDraw) {
        super(x, y, z, tagDirection, id, "entitydraw");
        this.entityDraw = vexEntityDraw;
    }

    public VexEntityDraw getEntityDraw() {
        return this.entityDraw;
    }
}


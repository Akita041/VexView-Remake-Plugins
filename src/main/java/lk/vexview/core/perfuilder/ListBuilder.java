package lk.vexview.core.perfuilder;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.misc.VexList;

public class ListBuilder {
    private final VexList list;
    private final List<VexComponent> children = new ArrayList<VexComponent>();

    public ListBuilder(String id, int x, int y, int width, int height) {
        this.list = new VexList(id, x, y, width, height);
    }

    public ListBuilder add(VexComponent vexComponent) {
        this.children.add(vexComponent);
        return this;
    }

    public VexList build() {
        this.list.setChildren(this.children);
        return this.list;
    }
}


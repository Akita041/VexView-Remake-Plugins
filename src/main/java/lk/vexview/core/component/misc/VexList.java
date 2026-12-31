package lk.vexview.core.component.misc;

import java.util.List;
import lk.vexview.core.component.VexComponent;
import lk.vexview.gui.components.VexComponents;

public class VexList extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private List<VexComponent> children;
    private int contentHeight;
    private int scrollOffset;

    public VexList() {
    }

    public VexList(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public int getY() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public String getType() {
        return this.getTypeTag();
    }

    @Override
    public String getTypeTag() {
        return "list";
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public List<VexComponent> getChildren() {
        return this.children;
    }

    public void setChildren(List<VexComponent> children) {
        this.children = children;
    }

    public int getContentHeight() {
        if (this.contentHeight > 0) {
            return this.contentHeight;
        }
        return this.height;
    }

    public void setContentHeight(int contentHeight) {
        this.contentHeight = contentHeight;
    }

    public int getScrollOffset() {
        return this.scrollOffset;
    }

    public void setScrollOffset(int scrollOffset) {
        this.scrollOffset = Math.max(0, scrollOffset);
    }
}


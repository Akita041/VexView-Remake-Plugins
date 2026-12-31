package lk.vexview.gui.components;

import java.util.ArrayList;
import java.util.List;

public class VexScrollingList extends VexComponents implements Cloneable, DynamicComponent {
    private int listX;
    private int listY;
    private int listWidth;
    private int listHeight;
    private int fullHeight;
    public List<ScrollingListComponent> list = new ArrayList<ScrollingListComponent>();
    private boolean defaultPosition;

    public VexScrollingList(int x, int y, int width, int height, int fullHeight) {
        this.listX = x;
        this.listY = y;
        this.listWidth = width;
        this.listHeight = height;
        this.fullHeight = fullHeight;
    }

    private void setDefaultPosition(boolean defaultPosition) {
        this.defaultPosition = defaultPosition;
    }

    public boolean isDefaultPosition() {
        return this.defaultPosition;
    }

    public void addComponent(ScrollingListComponent scrollingListComponent) {
        this.list.add(scrollingListComponent);
    }

    public List<ScrollingListComponent> getComponents() {
        return this.list;
    }

    @Override
    public int getX() {
        return this.listX;
    }

    @Override
    public int getY() {
        return this.listY;
    }

    @Override
    public int getWidth() {
        return this.listWidth;
    }

    @Override
    public int getHeight() {
        return this.listHeight;
    }

    @Override
    public String getType() {
        return "list";
    }

    @Override
    public String getTypeTag() {
        return "list";
    }

    public int getFullHeight() {
        return this.fullHeight;
    }

    public VexScrollingList clone() {
        try {
            VexScrollingList copy = (VexScrollingList) super.clone();
            copy.list = new ArrayList<>(this.list);
            return copy;
        } catch (CloneNotSupportedException cloneNotSupportedException) {
            throw new AssertionError(cloneNotSupportedException);
        }
    }
}


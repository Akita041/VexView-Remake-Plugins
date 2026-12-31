package lk.vexview.core.component;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.gui.components.VexComponents;

public class VexScrollingList extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private List<String> items;
    private int scrollPosition;
    private int visibleItemCount;
    private int itemHeight;
    private String itemColor;
    private List<VexComponent> nestedComponents = new ArrayList<VexComponent>();

    public VexScrollingList() {
    }

    public VexScrollingList(String id, int x, int y, int width, int height) {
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
        return "scrolling_list";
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

    public List<String> getItems() {
        return this.items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    public int getScrollPosition() {
        return this.scrollPosition;
    }

    public void setScrollPosition(int scrollPosition) {
        this.scrollPosition = scrollPosition;
    }

    public int getVisibleItemCount() {
        return this.visibleItemCount;
    }

    public void setVisibleItemCount(int visibleItemCount) {
        this.visibleItemCount = visibleItemCount;
    }

    public int getItemHeight() {
        return this.itemHeight;
    }

    public void setItemHeight(int itemHeight) {
        this.itemHeight = itemHeight;
    }

    public String getItemColor() {
        return this.itemColor;
    }

    public void setItemColor(String itemColor) {
        this.itemColor = itemColor;
    }

    public List<VexComponent> getNestedComponents() {
        return this.nestedComponents;
    }

    public void setNestedComponents(List<VexComponent> nestedComponents) {
        this.nestedComponents = nestedComponents;
    }
}


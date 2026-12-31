package lk.vexview.core.component;

import java.util.List;
import lk.vexview.gui.components.VexComponents;

public class VexHoverText extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private List<String> lines;
    private int showDelay;
    private String color;

    public VexHoverText() {
    }

    public VexHoverText(String id, int x, int y, int width, int height) {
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
        return "hover_text";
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

    public List<String> getLines() {
        return this.lines;
    }

    public void setLines(List<String> lines) {
        this.lines = lines;
    }

    public int getShowDelay() {
        return this.showDelay;
    }

    public void setShowDelay(int showDelay) {
        this.showDelay = showDelay;
    }

    public String getColor() {
        return this.color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}


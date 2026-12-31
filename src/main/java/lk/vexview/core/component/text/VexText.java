package lk.vexview.core.component.text;

import java.util.List;
import lk.vexview.gui.components.VexComponents;

public class VexText extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String content;
    private String color;
    private double scale = 1.0;
    private boolean shadow;
    private String align = "left";
    private List<String> lines;
    private List<String> hoverLines;
    private Object hoverData;

    public VexText() {
    }

    public VexText(String id, int x, int y, int width, int height) {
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
        return "text";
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

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getColor() {
        return this.color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getScale() {
        return this.scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }

    public boolean isShadow() {
        return this.shadow;
    }

    public void setShadow(boolean shadow) {
        this.shadow = shadow;
    }

    public String getAlign() {
        return this.align;
    }

    public void setAlign(String align) {
        this.align = align;
    }

    public List<String> getLines() {
        return this.lines;
    }

    public void setLines(List<String> lines) {
        this.lines = lines;
    }

    public List<String> getHoverLines() {
        return this.hoverLines;
    }

    public void setHoverLines(List<String> hoverLines) {
        this.hoverLines = hoverLines;
    }

    @Deprecated
    public Object getHov() {
        return this.hoverData;
    }

    @Deprecated
    public void setHov(Object hoverData) {
        this.hoverData = hoverData;
    }

    @Deprecated
    public String getTextValue() {
        return this.content;
    }

    @Deprecated
    public void setText(String text) {
        this.content = text;
    }
}


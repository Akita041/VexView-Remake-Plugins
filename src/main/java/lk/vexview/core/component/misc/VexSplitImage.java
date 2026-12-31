package lk.vexview.core.component.misc;

import lk.vexview.gui.components.VexComponents;

public class VexSplitImage extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String url;
    private int sliceLeft;
    private int sliceTop;
    private int sliceRight;
    private int sliceBottom;
    private int sourceWidth;
    private int sourceHeight;
    private boolean cropped;

    public VexSplitImage() {
    }

    public VexSplitImage(String id, int x, int y, int width, int height) {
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
        return "split_image";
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

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getSliceLeft() {
        return this.sliceLeft;
    }

    public void setSliceLeft(int sliceLeft) {
        this.sliceLeft = sliceLeft;
    }

    public int getSliceTop() {
        return this.sliceTop;
    }

    public void setSliceTop(int sliceTop) {
        this.sliceTop = sliceTop;
    }

    public int getSliceRight() {
        return this.sliceRight;
    }

    public void setSliceRight(int sliceRight) {
        this.sliceRight = sliceRight;
    }

    public int getSliceBottom() {
        return this.sliceBottom;
    }

    public void setSliceBottom(int sliceBottom) {
        this.sliceBottom = sliceBottom;
    }

    public int getSourceWidth() {
        return this.sourceWidth;
    }

    public void setSourceWidth(int sourceWidth) {
        this.sourceWidth = sourceWidth;
    }

    public int getSourceHeight() {
        return this.sourceHeight;
    }

    public void setSourceHeight(int sourceHeight) {
        this.sourceHeight = sourceHeight;
    }

    public boolean isCropped() {
        return this.cropped;
    }

    public void setCropped(boolean cropped) {
        this.cropped = cropped;
    }
}


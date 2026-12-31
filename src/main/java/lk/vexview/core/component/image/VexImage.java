package lk.vexview.core.component.image;

import lk.vexview.gui.components.VexComponents;

public class VexImage extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String url;
    private int imageWidth;
    private int imageHeight;
    private double xs = 1.0;
    private double ys = 1.0;
    private Object hoverData;

    public VexImage() {
    }

    public VexImage(String id, int x, int y, int width, int height) {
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
        return "image";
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

    public int getImageWidth() {
        return this.imageWidth;
    }

    public void setImageWidth(int imageWidth) {
        this.imageWidth = imageWidth;
    }

    public int getImageHeight() {
        return this.imageHeight;
    }

    public void setImageHeight(int imageHeight) {
        this.imageHeight = imageHeight;
    }

    @Deprecated
    public int getW() {
        return this.width;
    }

    @Deprecated
    public int getH() {
        return this.height;
    }

    @Deprecated
    public int getXs() {
        return (int)this.xs;
    }

    @Deprecated
    public int getYs() {
        return (int)this.ys;
    }

    public void setXs(double xs) {
        this.xs = xs;
    }

    public void setYs(double ys) {
        this.ys = ys;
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
    public void setHover(Object hover) {
    }
}


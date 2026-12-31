package lk.vexview.core.component.image;

import lk.vexview.gui.components.VexComponents;

public class VexMcImage extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String textureLocation;
    private int imageWidth;
    private int imageHeight;
    private int u;
    private int v;
    private int cropWidth;
    private int cropHeight;

    public VexMcImage() {
    }

    public VexMcImage(String id, int x, int y, int width, int height) {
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
        return "mc_image";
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

    public String getTextureLocation() {
        return this.textureLocation;
    }

    public void setTextureLocation(String textureLocation) {
        this.textureLocation = textureLocation;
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

    public int getU() {
        return this.u;
    }

    public void setU(int u) {
        this.u = u;
    }

    public int getV() {
        return this.v;
    }

    public void setV(int v) {
        this.v = v;
    }

    public int getCropWidth() {
        return this.cropWidth;
    }

    public void setCropWidth(int cropWidth) {
        this.cropWidth = cropWidth;
    }

    public int getCropHeight() {
        return this.cropHeight;
    }

    public void setCropHeight(int cropHeight) {
        this.cropHeight = cropHeight;
    }
}


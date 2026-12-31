package lk.vexview.hud;

import lk.vexview.gui.components.VexImage;

public class VexImageShow extends VexShow {
    private String url;
    private int imageWidth;
    private int imageHeight;
    private int width;
    private int height;
    private VexImage image;

    @Deprecated
    public VexImageShow(int id, String url, int x, int y, int imageWidth, int imageHeight, int width, int height, int time) {
        this.id = "" + id;
        this.url = url;
        this.x = x;
        this.y = y;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.width = width;
        this.height = height;
        this.time = time;
    }

    public VexImageShow(String id, String url, int x, int y, int z, int imageWidth, int imageHeight, int width, int height, int time) {
        this.id = id;
        this.url = url;
        this.x = x;
        this.y = y;
        this.z = z;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.width = width;
        this.height = height;
        this.time = time;
    }

    public VexImageShow(String id, String url, int x, int y, int imageWidth, int imageHeight, int width, int height, int time) {
        this.id = id;
        this.url = url;
        this.x = x;
        this.y = y;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.width = width;
        this.height = height;
        this.time = time;
    }

    @Deprecated
    public VexImageShow(int id, VexImage vexImage, int time) {
        this.id = "" + id;
        this.url = vexImage.getUrl();
        this.x = vexImage.getX();
        this.y = vexImage.getY();
        this.imageWidth = vexImage.getImageWidth();
        this.imageHeight = vexImage.getImageHeight();
        this.width = vexImage.getWidth();
        this.height = vexImage.getHeight();
        this.image = vexImage;
        this.time = time;
    }

    public VexImageShow(String id, VexImage vexImage, int time) {
        this.id = id;
        this.url = vexImage.getUrl();
        this.x = vexImage.getX();
        this.y = vexImage.getY();
        this.imageWidth = vexImage.getImageWidth();
        this.imageHeight = vexImage.getImageHeight();
        this.width = vexImage.getWidth();
        this.height = vexImage.getHeight();
        this.image = vexImage;
        this.time = time;
    }

    @Override
    public String getType() {
        return "image";
    }

    public String getUrl() {
        return this.url;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getImageWidth() {
        return this.imageWidth;
    }

    public int getImageHeight() {
        return this.imageHeight;
    }

    public VexImage getImage() {
        return this.image;
    }
}


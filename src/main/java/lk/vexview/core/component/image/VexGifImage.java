package lk.vexview.core.component.image;

import lk.vexview.gui.components.VexComponents;

public class VexGifImage extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String url;
    private int imageWidth;
    private int imageHeight;
    private int frames;
    private int delay;

    public VexGifImage() {
    }

    public VexGifImage(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public VexGifImage(String id, int x, int y, int width, int height, String url, int frames, int delay) {
        this(id, x, y, width, height);
        this.url = url;
        this.frames = frames;
        this.delay = delay;
    }

    @Deprecated
    public VexGifImage(String url, int x, int y, int width, int height, int interval) {
        this("gif", x, y, width, height, url, 1, 100);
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
        return "gif_image";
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

    public int getFrames() {
        return this.frames;
    }

    public void setFrames(int frames) {
        this.frames = frames;
    }

    public int getDelay() {
        return this.delay;
    }

    public void setDelay(int delay) {
        this.delay = delay;
    }

    @Deprecated
    public void setHover(Object hover) {
    }
}


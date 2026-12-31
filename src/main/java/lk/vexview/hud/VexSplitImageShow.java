package lk.vexview.hud;

import lk.vexview.gui.components.expand.VexSplitImage;

public class VexSplitImageShow extends VexShow {
    private int u;
    private int v;
    private int cropWidth;
    private int cropHeight;
    private String url;
    private int imageWidth;
    private int imageHeight;
    private int displayWidth;
    private int displayHeight;

    @Deprecated
    public VexSplitImageShow(int id, String url, int x, int y, int imageWidth, int imageHeight, int displayWidth, int displayHeight, int time, int cropWidth, int cropHeight, int u, int v) {
        this.id = "" + id;
        this.time = time;
        this.url = url;
        this.x = x;
        this.y = y;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.u = u;
        this.v = v;
        this.cropWidth = cropWidth;
        this.cropHeight = cropHeight;
    }

    public VexSplitImageShow(String id, String url, int x, int y, int z, int imageWidth, int imageHeight, int displayWidth, int displayHeight, int time, int cropWidth, int cropHeight, int u, int v) {
        this.id = id;
        this.time = time;
        this.url = url;
        this.x = x;
        this.y = y;
        this.z = z;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.u = u;
        this.v = v;
        this.cropWidth = cropWidth;
        this.cropHeight = cropHeight;
    }

    public VexSplitImageShow(String id, String url, int x, int y, int imageWidth, int imageHeight, int displayWidth, int displayHeight, int time, int cropWidth, int cropHeight, int u, int v) {
        this.id = id;
        this.time = time;
        this.url = url;
        this.x = x;
        this.y = y;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.u = u;
        this.v = v;
        this.cropWidth = cropWidth;
        this.cropHeight = cropHeight;
    }

    @Deprecated
    public VexSplitImageShow(int id, int time, VexSplitImage vexSplitImage) {
        this(String.valueOf(id), time, vexSplitImage);
    }

    public VexSplitImageShow(String id, int time, VexSplitImage image) {
        this(id, image.getUrl(), image.getX(), image.getY(), image.getImageWidth(), image.getImageHeight(),
                image.getWidth(), image.getHeight(), time, image.uWidth, image.vHeight, image.u, image.v);
    }

    @Override
    public String getType() {
        return "spiltimage";
    }

    public String getUrl() {
        return this.url;
    }

    public int getW() {
        return this.imageWidth;
    }

    public int getH() {
        return this.imageHeight;
    }

    public int getXs() {
        return this.displayWidth;
    }

    public int getYs() {
        return this.displayHeight;
    }

    public int getU() {
        return this.u;
    }

    public int getV() {
        return this.v;
    }

    public int getuWidth() {
        return this.cropWidth;
    }

    public int getvHeight() {
        return this.cropHeight;
    }
}


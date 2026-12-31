package lk.vexview.hud;

import lk.vexview.gui.components.expand.VexBase64Image;

public class VexBase64ImageShow extends VexShow {
    private int width;
    private int height;
    public VexBase64Image base64Image;

    public VexBase64ImageShow(VexBase64Image vexBase64Image) {
        this.x = vexBase64Image.getX();
        this.y = vexBase64Image.getY();
        this.width = vexBase64Image.getWidth();
        this.height = vexBase64Image.getHeight();
        this.id = vexBase64Image.getId();
        this.base64Image = vexBase64Image;
    }

    public VexBase64ImageShow(int time, VexBase64Image vexBase64Image) {
        this(vexBase64Image);
        this.time = time;
    }

    public VexBase64ImageShow(int time, int z, VexBase64Image vexBase64Image) {
        this(time, vexBase64Image);
        this.z = z;
    }

    @Override
    public String getType() {
        return "base64image";
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}


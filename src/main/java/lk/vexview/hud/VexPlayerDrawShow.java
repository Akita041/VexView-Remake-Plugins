package lk.vexview.hud;

import lk.vexview.gui.components.VexPlayerDraw;

public class VexPlayerDrawShow extends VexShow {
    private VexPlayerDraw playerDraw;
    private boolean rotate;

    public VexPlayerDrawShow(String id, VexPlayerDraw vexPlayerDraw, int time, boolean rotate) {
        this.id = id;
        this.x = vexPlayerDraw.getX();
        this.y = vexPlayerDraw.getY();
        this.time = time;
        this.playerDraw = vexPlayerDraw;
        this.rotate = rotate;
    }

    public VexPlayerDrawShow(String id, VexPlayerDraw vexPlayerDraw, int time, boolean rotate, int z) {
        this(id, vexPlayerDraw, time, rotate);
        this.z = z;
    }

    @Override
    public String getType() {
        return "playerdraw";
    }

    public boolean isRotate() {
        return this.rotate;
    }

    public VexPlayerDraw getPlayerDraw() {
        return this.playerDraw;
    }
}


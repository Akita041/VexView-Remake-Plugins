package lk.vexview.hud;

import lk.vexview.gui.components.VexEntityDraw;

public class VexEntityDrawShow extends VexShow {
    private VexEntityDraw entityDraw;
    private boolean rotate;

    public VexEntityDrawShow(String id, VexEntityDraw vexEntityDraw, int time, boolean rotate) {
        this.id = id;
        this.x = vexEntityDraw.getX();
        this.y = vexEntityDraw.getY();
        this.time = time;
        this.entityDraw = vexEntityDraw;
        this.rotate = rotate;
    }

    public VexEntityDrawShow(String id, VexEntityDraw vexEntityDraw, int time, boolean rotate, int z) {
        this(id, vexEntityDraw, time, rotate);
        this.z = z;
    }

    public VexEntityDraw getEntityDraw() {
        return this.entityDraw;
    }

    public boolean isRotate() {
        return this.rotate;
    }

    @Override
    public String getType() {
        return "entitydraw";
    }
}


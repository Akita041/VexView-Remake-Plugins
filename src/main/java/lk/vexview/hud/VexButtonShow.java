package lk.vexview.hud;

import lk.vexview.gui.components.VexButton;

public class VexButtonShow extends VexShow {
    private VexButton button;

    public VexButtonShow(String id, VexButton vexButton, int time) {
        this.id = id;
        this.button = vexButton;
        this.x = vexButton.getX();
        this.y = vexButton.getY();
        this.time = time;
    }

    public VexButtonShow(String id, VexButton vexButton, int time, int z) {
        this.id = id;
        this.button = vexButton;
        this.x = vexButton.getX();
        this.y = vexButton.getY();
        this.z = z;
        this.time = time;
    }

    public Object getButtonId() {
        return this.button.getId();
    }

    public VexButton getButton() {
        return this.button;
    }

    @Override
    public String getType() {
        return "button";
    }
}

package lk.vexview.gui.components.expand;

import lk.vexview.gui.components.VexTextField;

public class VexColorfulTextField extends VexTextField {
    private int mainColorValue;
    private int sideColorValue;

    public VexColorfulTextField(int x, int y, int width, int height, int maxLength, int id, int mainColor, int sideColor) {
        super(x, y, width, height, maxLength, id);
        this.mainColorValue = mainColor;
        this.sideColorValue = sideColor;
    }

    public VexColorfulTextField(int x, int y, int width, int height, int maxLength, int id, int mainColor, int sideColor, String value) {
        super(x, y, width, height, maxLength, id, value);
        this.mainColorValue = mainColor;
        this.sideColorValue = sideColor;
    }

    @Override
    public String getType() {
        return "colortextfield";
    }

    @Override
    public String getTypeTag() {
        return "colortextfield";
    }

    public int getSide_color() {
        return this.sideColorValue;
    }

    public int getMain_color() {
        return this.mainColorValue;
    }
}


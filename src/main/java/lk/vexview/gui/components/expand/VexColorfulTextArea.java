package lk.vexview.gui.components.expand;

import java.util.List;
import lk.vexview.gui.components.VexTextArea;

public class VexColorfulTextArea extends VexTextArea {
    public VexColorfulTextArea(int x, int y, int width, int height, int maxLength, int id, int mainColor, int sideColor) {
        super(x, y, width, height, maxLength, id);
        this.main_color = mainColor;
        this.side_color = sideColor;
    }

    public VexColorfulTextArea(int x, int y, int width, int height, int maxLength, int id, int mainColor, int sideColor, List<String> lines) {
        super(x, y, width, height, maxLength, id, lines);
        this.main_color = mainColor;
        this.side_color = sideColor;
    }
}


package lk.vexview.gui.components;

import java.util.ArrayList;
import java.util.List;

public class VexHoverText extends lk.vexview.core.component.VexHoverText {
    public VexHoverText() {
    }

    public VexHoverText(List<String> lines) {
        super("hover", 0, 0, 100, lines.size() * 10);
        this.setLines(new ArrayList<String>(lines));
    }
}


package lk.vexview.core.perfuilder;

import java.util.Arrays;
import java.util.List;
import lk.vexview.core.component.VexHoverText;

public class HoverTextBuilder {
    private final VexHoverText component;

    public HoverTextBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexHoverText(id, x, y, width, height);
    }

    public HoverTextBuilder lines(List<String> lines) {
        this.component.setLines(lines);
        return this;
    }

    public HoverTextBuilder lines(String ... stringArray) {
        this.component.setLines(Arrays.asList(stringArray));
        return this;
    }

    public HoverTextBuilder delay(int delay) {
        this.component.setShowDelay(delay);
        return this;
    }

    public HoverTextBuilder color(String color) {
        this.component.setColor(color);
        return this;
    }

    public VexHoverText build() {
        return this.component;
    }
}


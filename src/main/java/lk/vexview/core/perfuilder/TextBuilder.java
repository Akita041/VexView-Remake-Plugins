package lk.vexview.core.perfuilder;

import lk.vexview.core.component.text.VexText;

public class TextBuilder {
    private final VexText component;

    public TextBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexText(id, x, y, width, height);
    }

    public TextBuilder content(String content) {
        this.component.setContent(content);
        return this;
    }

    public TextBuilder color(String color) {
        this.component.setColor(color);
        return this;
    }

    public TextBuilder scale(double scale) {
        this.component.setScale(scale);
        return this;
    }

    public TextBuilder shadow(boolean shadow) {
        this.component.setShadow(shadow);
        return this;
    }

    public TextBuilder align(String align) {
        this.component.setAlign(align);
        return this;
    }

    public VexText build() {
        return this.component;
    }
}


package lk.vexview.gui.components;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VexText extends lk.vexview.core.component.text.VexText implements DynamicComponent, ExtraComponent, HoverTextComponent, ScrollingListComponent {
    private VexHoverText hover;

    public VexText() {
    }

    public VexHoverText getHover() {
        return this.hover;
    }

    @Override
    public void setHover(VexHoverText hover) {
        this.hover = hover;
        if (hover == null || hover.getLines() == null) {
            this.setHoverLines(List.of());
            return;
        }
        ArrayList<String> hoverLines = new ArrayList<String>();
        for (String line : hover.getLines()) {
            hoverLines.add(String.valueOf(line));
        }
        this.setHoverLines(hoverLines);
    }

    @Override
    public void setHover(List<String> hover) {
        this.setHover(new VexHoverText(hover == null ? List.of() : hover));
    }

    public VexText(String id, int x, int y, int width, int height) {
        super(id, x, y, width, height);
    }

    public VexText(int x, int y, List<String> lines, double scale) {
        super("text", x, y, 100, lines.size() * 10);
        this.setLines(new ArrayList<String>(lines));
        this.setContent(String.join((CharSequence)"\n", lines));
        this.setScale(scale);
    }

    public VexText(int x, int y, List<String> lines) {
        this(x, y, lines, 1.0);
    }

    public VexText(int x, int y, List<String> lines, VexHoverText vexHoverText) {
        this(x, y, lines, 1.0, vexHoverText, 10);
    }

    public VexText(int x, int y, List<String> lines, double scale, VexHoverText vexHoverText, int hoverWidth) {
        this(x, y, lines, scale);
        this.setHover(vexHoverText);
    }

    public VexText(int id, int x, int y, List<String> lines, double scale) {
        super(String.valueOf(id), x, y, 100, lines.size() * 10);
        this.setLines(new ArrayList<String>(lines));
        this.setContent(String.join((CharSequence)"\n", lines));
        this.setScale(scale);
    }

    public VexText(int id, int x, int y, List<String> lines) {
        this(id, x, y, lines, 1.0);
    }

    public List<String> getText() {
        List<String> lines = this.getLines();
        if (lines != null) {
            return Collections.unmodifiableList(lines);
        }
        if (this.getContent() == null || this.getContent().isEmpty()) {
            return List.of();
        }
        return List.of(this.getContent());
    }
}


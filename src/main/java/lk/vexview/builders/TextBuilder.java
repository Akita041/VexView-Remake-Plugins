package lk.vexview.builders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexText;
import lk.vexview.hud.VexTextShow;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexTextTag;

public class TextBuilder extends Locator {
    protected int textWidth;
    protected List<String> lines;
    protected double scale = 1.0;
    protected VexHoverText hover;

    protected TextBuilder() {
    }

    public static TextBuilder builder() {
        return new TextBuilder();
    }

    public TextBuilder scale(double scale) {
        this.scale = scale;
        return this;
    }

    @Override
    public TextBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public TextBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public TextBuilder addLine(String line) {
        this.ensureLines();
        this.lines.add(line);
        return this;
    }

    public TextBuilder addLines(Collection<String> collection) {
        this.ensureLines();
        this.lines.addAll(collection);
        return this;
    }

    public TextBuilder lines(List<String> lines) {
        this.lines = lines;
        return this;
    }

    public VexText build() {
        this.ensureLines();
        if (this.hover == null) {
            return new VexText(this.xOffset, this.yOffset, this.lines, this.scale);
        }
        return new VexText(this.xOffset, this.yOffset, this.lines, this.scale, this.hover, this.textWidth);
    }

    public TextBuilder hover(VexHoverText vexHoverText, int hoverWidth) {
        this.hover = vexHoverText;
        this.textWidth = hoverWidth;
        return this;
    }

    public VexHoverText buildHover() {
        this.ensureLines();
        return new VexHoverText(this.lines);
    }

    private void ensureLines() {
        if (this.lines == null) {
            this.lines = new ArrayList<String>();
        }
    }

    public VexTextShow toHUD(String id, int time, int z) {
        this.ensureLines();
        return new VexTextShow(id, this.xOffset, this.yOffset, z, this.lines, time);
    }

    public VexTextTag toTag(String id, double x, double y, double z, boolean background, TagDirection tagDirection) {
        this.ensureLines();
        if (this.lines.isEmpty()) {
            throw new NullPointerException("No any line in this builder.");
        }
        if (this.lines.size() != 1) {
            throw new IllegalArgumentException("Expected 1 line but get " + this.lines.size() + " lines.");
        }
        return new VexTextTag(id, x, y, z, this.lines.get(0), background, tagDirection);
    }

    @Override
    public TextBuilder copy(Locator locator) {
        TextBuilder textBuilder = new TextBuilder();
        this.copyLocationTo(textBuilder, locator);
        textBuilder.textWidth = this.textWidth;
        textBuilder.lines = this.lines == null ? null : new ArrayList<String>(this.lines);
        textBuilder.scale = this.scale;
        textBuilder.hover = this.hover;
        return textBuilder;
    }
}


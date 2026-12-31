package lk.vexview.core.perfuilder;

import lk.vexview.core.component.VexTextArea;

public class TextAreaBuilder {
    private final VexTextArea component;

    public TextAreaBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexTextArea(id, x, y, width, height);
    }

    public TextAreaBuilder placeholder(String placeholder) {
        this.component.setPlaceholder(placeholder);
        return this;
    }

    public TextAreaBuilder maxLength(int maxLength) {
        this.component.setMaxLength(maxLength);
        return this;
    }

    public TextAreaBuilder rows(int rows) {
        this.component.setRows(rows);
        return this;
    }

    public TextAreaBuilder value(String value) {
        this.component.setValue(value);
        return this;
    }

    public VexTextArea build() {
        return this.component;
    }
}


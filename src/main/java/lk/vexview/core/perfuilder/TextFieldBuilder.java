package lk.vexview.core.perfuilder;

import lk.vexview.core.component.VexTextField;

public class TextFieldBuilder {
    private final VexTextField component;

    public TextFieldBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexTextField(id, x, y, width, height);
    }

    public TextFieldBuilder placeholder(String placeholder) {
        this.component.setPlaceholder(placeholder);
        return this;
    }

    public TextFieldBuilder maxLength(int maxLength) {
        this.component.setMaxLength(maxLength);
        return this;
    }

    public TextFieldBuilder value(String value) {
        this.component.setValue(value);
        return this;
    }

    public TextFieldBuilder focused(boolean focused) {
        this.component.setFocused(focused);
        return this;
    }

    public VexTextField build() {
        return this.component;
    }
}


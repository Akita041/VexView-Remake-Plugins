package lk.vexview.core.perfuilder;

import lk.vexview.core.component.button.VexButton;

public class ButtonBuilder {
    private final VexButton component;

    public ButtonBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexButton(id, x, y, width, height);
    }

    public ButtonBuilder text(String text) {
        this.component.setText(text);
        return this;
    }

    public ButtonBuilder image(String imageUrl) {
        this.component.setImageUrl(imageUrl);
        return this;
    }

    public ButtonBuilder hover(String hover) {
        this.component.setHoverText(hover);
        return this;
    }

    public ButtonBuilder function(String function) {
        this.component.setFunction(function);
        return this;
    }

    public VexButton build() {
        return this.component;
    }
}


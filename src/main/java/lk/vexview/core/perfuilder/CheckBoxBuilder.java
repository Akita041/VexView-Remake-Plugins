package lk.vexview.core.perfuilder;

import lk.vexview.core.component.VexCheckBox;

public class CheckBoxBuilder {
    private final VexCheckBox component;

    public CheckBoxBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexCheckBox(id, x, y, width, height);
    }

    public CheckBoxBuilder text(String text) {
        this.component.setText(text);
        return this;
    }

    public CheckBoxBuilder checked(boolean checked) {
        this.component.setChecked(checked);
        return this;
    }

    public CheckBoxBuilder checkColor(String checkColor) {
        this.component.setCheckColor(checkColor);
        return this;
    }

    public VexCheckBox build() {
        return this.component;
    }
}


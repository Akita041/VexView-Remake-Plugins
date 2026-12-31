package lk.vexview.builders;

import java.util.Objects;
import lk.vexview.gui.components.VexCheckBox;
import lk.vexview.gui.components.VexHoverText;

public class CheckboxBuilder extends Locator {
    protected int id;
    protected boolean checked;
    protected int width;
    protected int height;
    protected VexHoverText hover;
    protected String background;
    protected String focus;

    protected CheckboxBuilder() {
    }

    public static CheckboxBuilder builder() {
        return new CheckboxBuilder();
    }

    public CheckboxBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public CheckboxBuilder id(int id) {
        this.id = id;
        return this;
    }

    @Override
    public CheckboxBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public CheckboxBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public CheckboxBuilder hover(VexHoverText vexHoverText) {
        this.hover = vexHoverText;
        return this;
    }

    public CheckboxBuilder checked(boolean checked) {
        this.checked = checked;
        return this;
    }

    public CheckboxBuilder background(String backgroundUrl, String hoverUrl) {
        this.background = backgroundUrl;
        this.focus = hoverUrl;
        return this;
    }

    public VexCheckBox build() {
        Objects.requireNonNull(this.background, "Checkbox's address cannot be null");
        Objects.requireNonNull(this.focus, "Checkbox's address cannot be null");
        VexCheckBox vexCheckBox = new VexCheckBox(this.id, this.background, this.focus, this.xOffset, this.yOffset, this.width, this.height, this.checked);
        if (this.hover != null) {
            vexCheckBox.setHover(this.hover);
        }
        return vexCheckBox;
    }

    @Override
    public CheckboxBuilder copy(Locator locator) {
        CheckboxBuilder checkboxBuilder = new CheckboxBuilder();
        this.copyLocationTo(checkboxBuilder, locator);
        checkboxBuilder.id = this.id;
        checkboxBuilder.checked = this.checked;
        checkboxBuilder.width = this.width;
        checkboxBuilder.height = this.height;
        checkboxBuilder.hover = this.hover;
        checkboxBuilder.background = this.background;
        checkboxBuilder.focus = this.focus;
        return checkboxBuilder;
    }
}


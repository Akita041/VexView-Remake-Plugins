package lk.vexview.builders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.VexTextArea;
import lk.vexview.gui.components.VexTextField;
import lk.vexview.gui.components.expand.VexColorfulTextArea;
import lk.vexview.gui.components.expand.VexColorfulTextField;

public class InputFieldBuilder extends Locator {
    protected int width;
    protected int height;
    protected int maxLength = Integer.MAX_VALUE;
    protected int id;
    protected String value = "";
    protected boolean isArea;
    protected VexHoverText hover;
    protected Color main_color;
    protected Color side_color;

    protected InputFieldBuilder() {
    }

    public static InputFieldBuilder builder() {
        return new InputFieldBuilder();
    }

    @Override
    public InputFieldBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public InputFieldBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public InputFieldBuilder hover(VexHoverText vexHoverText) {
        this.hover = vexHoverText;
        return this;
    }

    public InputFieldBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public InputFieldBuilder maxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    public InputFieldBuilder id(int id) {
        this.id = id;
        return this;
    }

    public InputFieldBuilder area() {
        this.isArea = true;
        return this;
    }

    public InputFieldBuilder field() {
        this.isArea = false;
        return this;
    }

    public InputFieldBuilder fieldColor(Color color, Color sideColor) {
        return this.color(color, sideColor);
    }

    public InputFieldBuilder color(Color color, Color sideColor) {
        this.main_color = color;
        this.side_color = sideColor;
        return this;
    }

    public VexTextField buildField() {
        VexTextField vexTextField;
        vexTextField = this.main_color != null && this.side_color != null ? new VexColorfulTextField(this.xOffset, this.yOffset, this.width, this.height, this.maxLength, this.id, this.main_color.code, this.side_color.code, this.value) : new VexTextField(this.xOffset, this.yOffset, this.width, this.height, this.maxLength, this.id, this.value);
        if (this.hover != null) {
            vexTextField.setHover(this.hover);
        }
        return vexTextField;
    }

    public VexTextArea buildArea() {
        VexTextArea vexTextArea;
        vexTextArea = this.main_color != null && this.side_color != null ? new VexColorfulTextArea(this.xOffset, this.yOffset, this.width, this.height, this.maxLength, this.id, this.main_color.code, this.side_color.code, InputFieldBuilder.split(this.value)) : new VexTextArea(this.xOffset, this.yOffset, this.width, this.height, this.maxLength, this.id, InputFieldBuilder.split(this.value));
        if (this.hover != null) {
            vexTextArea.setHover(this.hover);
        }
        return vexTextArea;
    }

    public static List<String> split(String text) {
        if (text == null) {
            return Collections.emptyList();
        }
        if (text.indexOf(10) < 0) {
            return Collections.singletonList(text);
        }
        return new ArrayList<String>(List.of(text.split("\\n", -1)));
    }

    public VexComponents build() {
        if (this.isArea) {
            return this.buildArea();
        }
        return this.buildField();
    }

    public InputFieldBuilder value(String value) {
        this.value = value;
        return this;
    }

    @Override
    public InputFieldBuilder copy(Locator locator) {
        InputFieldBuilder inputFieldBuilder = new InputFieldBuilder();
        this.copyLocationTo(inputFieldBuilder, locator);
        inputFieldBuilder.width = this.width;
        inputFieldBuilder.height = this.height;
        inputFieldBuilder.maxLength = this.maxLength;
        inputFieldBuilder.id = this.id;
        inputFieldBuilder.value = this.value;
        inputFieldBuilder.isArea = this.isArea;
        inputFieldBuilder.hover = this.hover;
        inputFieldBuilder.main_color = this.main_color;
        inputFieldBuilder.side_color = this.side_color;
        return inputFieldBuilder;
    }
}

